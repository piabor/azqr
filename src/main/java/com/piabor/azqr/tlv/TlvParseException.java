package com.piabor.azqr.tlv;

/**
 * Thrown when TLV parsing fails due to malformed input.
 *
 * @author <a href="https://github.com/piabor">Emil Suleymanli</a>
 */
public class TlvParseException extends RuntimeException {

  /**
   * Creates a parse exception with the given message.
   *
   * @param message error message
   */
  public TlvParseException(String message) {
    super(message);
  }

}
