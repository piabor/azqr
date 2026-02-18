package com.piabor.azqr.tlv;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reflection-based TLV encoder/decoder for EMV-style QR payloads.
 *
 * <p>Supports:
 * <ul>
 *   <li>TLV parsing (ID + LEN + VALUE)</li>
 *   <li>Nested templates</li>
 *   <li>Field-level validation via {@link TlvField}</li>
 *   <li>CRC-16/CCITT verification (tag 63)</li>
 * </ul>
 *
 * <p>This class is internal and not intended for direct use by library consumers.
 *
 * @author <a href="https://github.com/piabor">Emil Suleymanli</a>
 * @author <a href="https://github.com/narmin-h">Narmin Huseynli</a>
 */
public final class TlvCodec {

  private static final DateTimeFormatter DT14 = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

  private TlvCodec() {
  }

  /**
   * Decodes a TLV QR string into a typed root object.
   *
   * @param <T>       root payload type
   * @param qr        TLV-encoded QR string
   * @param rootClass target payload class
   * @return decoded object instance
   * @throws TlvParseException      if TLV structure is invalid
   * @throws TlvValidationException if validation fails (required fields, lengths, CRC, etc.)
   */
  public static <T> T decodeRoot(String qr, Class<T> rootClass) {
    if (qr == null) {
      throw new TlvParseException("QR is null");
    }

    Map<String, String> tlv = parseTlv(qr);

    // CRC verify if present
    String crcValue = tlv.get("63");
    if (crcValue != null) {
      String expected = computeCrcForRoot(qr);
      if (!expected.equalsIgnoreCase(crcValue)) {
        throw new TlvValidationException(
            "CRC mismatch. expected=" + expected + " actual=" + crcValue);
      }
    }

    T root = decodeObject(tlv, rootClass);

    return root;
  }

  /**
   * Encodes a payload object into a TLV QR string and appends CRC.
   *
   * @param payload payload object
   * @return encoded QR string
   */
  public static String encodeRoot(Object payload) {
    if (payload == null) {
      throw new TlvValidationException("Payload is null");
    }

    String withoutCrc = encodeObject(payload, true);

    // append CRC placeholder "6304" + "0000"
    String base = withoutCrc + "6304";
    String crc = crc16ccittHex(base);
    return withoutCrc + "6304" + crc;
  }

  // -------------------------
  // TLV parsing / encoding
  // -------------------------

  private static Map<String, String> parseTlv(String s) {
    Map<String, String> map = new LinkedHashMap<>();
    int i = 0;
    while (i < s.length()) {
      if (i + 4 > s.length()) {
        throw new TlvParseException("Invalid TLV at pos " + i);
      }
      String id = s.substring(i, i + 2);
      String lenStr = s.substring(i + 2, i + 4);
      int len;
      try {
        len = Integer.parseInt(lenStr);
      } catch (Exception e) {
        throw new TlvParseException("Invalid length '" + lenStr + "' for id " + id);
      }
      i += 4;
      if (i + len > s.length()) {
        throw new TlvParseException("Value length out of range for id " + id);
      }
      String value = s.substring(i, i + len);
      i += len;
      map.put(id, value);
    }
    return map;
  }

  @SuppressWarnings("MethodLength")
  private static <T> T decodeObject(Map<String, String> tlv, Class<T> clazz) {
    try {
      T obj = clazz.getDeclaredConstructor().newInstance();
      for (Field f : allFields(clazz)) {
        TlvField meta = f.getAnnotation(TlvField.class);
        if (meta == null) {
          continue;
        }

        String raw = tlv.get(meta.id());
        if (raw == null) {
          if (meta.required()) {
            throw new TlvValidationException(
                "Missing required field id=" + meta.id() + " (" + clazz.getSimpleName() + "."
                    + f.getName() + ")");
          }
          continue;
        }

        validateRaw(meta, raw, clazz.getSimpleName() + "." + f.getName());

        f.setAccessible(true);
        if (meta.type() == TlvType.TEMPLATE) {
          Map<String, String> inner = parseTlv(raw);
          Object nested = decodeObject(inner, f.getType());
          f.set(obj, nested);
        } else if (meta.type() == TlvType.CRC) {
          f.set(obj, raw);
        } else {
          Object v = convertToFieldType(f.getType(), raw);
          f.set(obj, v);
        }
      }
      return obj;
    } catch (TlvValidationException e) {
      throw e;
    } catch (Exception e) {
      throw new TlvParseException("Decode error for " + clazz.getName() + ": " + e.getMessage());
    }
  }

  @SuppressWarnings("MethodLength")
  private static String encodeObject(Object obj, boolean skipCrc) {
    Class<?> clazz = obj.getClass();

    List<Field> fields = new ArrayList<>();
    for (Field f : allFields(clazz)) {
      if (f.getAnnotation(TlvField.class) != null) {
        fields.add(f);
      }
    }

    // Sort fields by order attribute (if specified), otherwise by TLV tag ID
    fields.sort((f1, f2) -> compareFieldsByOrder(
        f1.getAnnotation(TlvField.class),
        f2.getAnnotation(TlvField.class)
    ));

    StringBuilder sb = new StringBuilder();
    for (Field f : fields) {
      TlvField meta = f.getAnnotation(TlvField.class);
      if (skipCrc && meta.type() == TlvType.CRC) {
        continue;
      }

      try {
        f.setAccessible(true);
        Object value = f.get(obj);

        if (value == null) {
          if (meta.required()) {
            throw new TlvValidationException(
                "Required field is null: " + clazz.getSimpleName() + "." + f.getName() + " (id="
                    + meta.id() + ")");
          }
          continue;
        }

        String raw;
        if (meta.type() == TlvType.TEMPLATE) {
          raw = encodeObject(value, true);
        } else {
          raw = convertToString(value);

          // Preserve leading zeros for numeric fields when minLen requires it (e.g., "01")
          raw = padLeftZerosIfNeeded(meta, raw);
        }

        validateRaw(meta, raw, clazz.getSimpleName() + "." + f.getName());

        sb.append(meta.id());
        sb.append(twoDigits(raw.length()));
        sb.append(raw);
      } catch (TlvValidationException e) {
        throw e;
      } catch (Exception e) {
        throw new TlvParseException("Encode error for " + clazz.getName() + ": " + e.getMessage());
      }
    }
    return sb.toString();
  }

  private static Object convertToFieldType(Class<?> type, String raw) {
    if (type == String.class) {
      return raw;
    }
    if (type == Integer.class || type == int.class) {
      return Integer.valueOf(raw);
    }
    if (type == BigDecimal.class) {
      return new BigDecimal(raw);
    }
    if (type == LocalDateTime.class) {
      return LocalDateTime.parse(raw, DT14);
    }
    // fallback
    return raw;
  }

  private static String convertToString(Object value) {
    if (value instanceof LocalDateTime) {
      return ((LocalDateTime) value).format(DT14);
    }
    return String.valueOf(value);
  }

  @SuppressWarnings("MethodLength")
  private static void validateRaw(TlvField meta, String raw, String path) {
    if (raw == null) {
      return;
    }

    // some fields allow "***" placeholders in the spec; accept it globally
    if ("***".equals(raw)) {
      return;
    }

    int len = raw.length();
    if (meta.minLen() > 0 && len < meta.minLen()) {
      throw new TlvValidationException(
          path + " length " + len + " < minLen " + meta.minLen() + " (id=" + meta.id() + ")");
    }
    if (meta.maxLen() > 0 && len > meta.maxLen()) {
      throw new TlvValidationException(
          path + " length " + len + " > maxLen " + meta.maxLen() + " (id=" + meta.id() + ")");
    }

    String fmt = meta.format();
    if (fmt == null || fmt.equals("-") || fmt.isEmpty()) {
      return;
    }

    boolean ok;
    switch (fmt) {
      case "n":
        ok = raw.matches("^[0-9]+$");
        break;
      case "a":
        ok = raw.matches("^[A-Za-z]+$");
        break;
      case "an":
        ok = raw.matches("^[A-Za-z0-9]+$");
        break;
      case "ans":
        ok = raw.matches("^[A-Za-z0-9\\.,\\-_!~]+$");
        break;
      case "u":
        ok = true;
        break; // UTF-8 text; we don’t restrict further
      default:
        ok = true;
        break;
    }
    if (!ok) {
      throw new TlvValidationException(
          path + " format mismatch (format=" + fmt + ", id=" + meta.id() + ", value=" + raw + ")");
    }
  }

  private static String twoDigits(int n) {
    if (n < 0 || n > 99) {
      throw new TlvValidationException("TLV length out of range: " + n);
    }
    return (n < 10) ? ("0" + n) : String.valueOf(n);
  }

  private static List<Field> allFields(Class<?> c) {
    List<Field> out = new ArrayList<>();
    Class<?> cur = c;
    while (cur != null && cur != Object.class) {
      out.addAll(Arrays.asList(cur.getDeclaredFields()));
      cur = cur.getSuperclass();
    }
    return out;
  }

  /*
   * Compares two TLV fields for ordering during encoding.
   * Fields with explicit order come first, sorted by order value.
   * Fields without order are sorted by tag ID.
   */
  private static int compareFieldsByOrder(TlvField field1, TlvField field2) {
    int order1 = field1.order();
    int order2 = field2.order();

    boolean field1HasOrder = order1 >= 0;
    boolean field2HasOrder = order2 >= 0;

    if (field1HasOrder != field2HasOrder) {
      return field1HasOrder ? -1 : 1;
    }

    return field1HasOrder
        ? Integer.compare(order1, order2)
        : field1.id().compareTo(field2.id());
  }

  // -------------------------
  // CRC
  // -------------------------

  @SuppressWarnings("MethodLength")
  private static String computeCrcForRoot(String fullQr) {
    if (fullQr == null) {
      throw new TlvValidationException("QR is null");
    }

    int i = 0;
    while (true) {
      if (i + 4 > fullQr.length()) {
        throw new TlvValidationException("CRC field (63) not found at root");
      }

      String id = fullQr.substring(i, i + 2);
      String lenStr = fullQr.substring(i + 2, i + 4);

      int len;
      try {
        len = Integer.parseInt(lenStr);
      } catch (Exception e) {
        throw new TlvValidationException(
            "Invalid length '" + lenStr + "' for id " + id + " at pos " + i);
      }

      int valueStart = i + 4;
      int valueEnd = valueStart + len;
      if (valueEnd > fullQr.length()) {
        throw new TlvValidationException("Value length out of range for id " + id + " at pos " + i);
      }

      if ("63".equals(id)) {
        if (len != 4) {
          throw new TlvValidationException("CRC length must be 04, but was " + lenStr);
        }
        String base = fullQr.substring(0, valueStart);

        return crc16ccittHex(base);
      }

      i = valueEnd;
    }
  }

  private static String crc16ccittHex(String data) {
    int crc = 0xFFFF;
    int poly = 0x1021;

    int len = data.length();
    for (int i = 0; i < len; i++) {
      crc ^= data.charAt(i) << 8;
      for (int j = 0; j < 8; j++) {
        crc = ((crc & 0x8000) != 0) ? ((crc << 1) ^ poly) : (crc << 1);
      }
    }
    crc &= 0xFFFF;

    return String.format("%04X", crc);
  }

  private static String padLeftZerosIfNeeded(TlvField meta, String raw) {
    if (raw == null) {
      return null;
    }

    /*
     * Only pad numeric fields (format "n") or "ans" fields
     * that are purely numeric (no decimal point)
     */
    boolean shouldPad = "n".equals(meta.format())
        || ("ans".equals(meta.format()) && raw.matches("^[0-9]+$"));

    if (!shouldPad) {
      return raw;
    }

    int min = meta.minLen();
    if (min <= 0 || raw.length() >= min) {
      return raw;
    }

    StringBuilder sb = new StringBuilder(min);
    for (int i = raw.length(); i < min; i++) {
      sb.append('0');
    }
    sb.append(raw);
    return sb.toString();
  }

}
