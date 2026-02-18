package com.piabor.azqr.tlv;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a field as a TLV-mapped element in the AzQR specification.
 *
 * <p>Used by {@link TlvCodec} for reflection-based encoding and decoding.
 *
 * @author <a href="https://github.com/piabor">Emil Suleymanli</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface TlvField {

  /**
   * TLV tag ID (two digits), e.g. "00", "59", "63".
   *
   * @return tag ID
   */
  String id();

  /**
   * Value format from spec.
   * <ul>
   *   <li>n: numeric</li>
   *   <li>a: alphabetic</li>
   *   <li>an: alphanumeric</li>
   *   <li>ans: alphanumeric + symbols</li>
   *   <li>u: UTF-8 text</li>
   *   <li>-: no format restriction</li>
   * </ul>
   *
   * @return format code
   */
  String format();

  /**
   * Minimum allowed length for the raw TLV value.
   *
   * @return minimum length
   */
  int minLen() default 0;

  /**
   * Maximum allowed length for the raw TLV value.
   *
   * @return maximum length
   */
  int maxLen() default 99;

  /**
   * Whether this field must be present in the TLV payload.
   *
   * @return true if required
   */
  boolean required() default false;

  /**
   * Spec status: M (mandatory), C (conditional), O (optional).
   *
   * @return status code
   */
  String status() default "O";

  /**
   * TLV element type.
   *
   * @return element type
   */
  TlvType type() default TlvType.PRIMITIVE;

  /**
   * Order for encoding. Fields are encoded in ascending order value.
   * If not specified (default -1), fields are encoded in tag ID order.
   * This preserves the original QR field order during decode/encode roundtrip.
   *
   * @return order value (0-based), or -1 for unspecified
   */
  int order() default -1;

}
