package com.piabor.azqr.tlv;

/**
 * TLV element type for AzQR mapping.
 *
 * @author <a href="https://github.com/piabor">Emil Suleymanli</a>
 */
public enum TlvType {

  /**
   * A regular TLV value (String/number/date).
   */
  PRIMITIVE,

  /**
   * A nested TLV template (value contains inner TLV).
   */
  TEMPLATE,

  /**
   * CRC tag (63). Handled specially during encode/decode.
   */
  CRC

}
