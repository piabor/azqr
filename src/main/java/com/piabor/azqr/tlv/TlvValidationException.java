package com.piabor.azqr.tlv;

/**
 * Thrown when TLV validation rules are violated (required fields, length, format, CRC).
 *
 * @author <a href="https://github.com/piabor">Emil Suleymanli</a>
 */
public class TlvValidationException extends RuntimeException {

  /**
   * Creates a validation exception with the given message.
   *
   * @param message error message
   */
  public TlvValidationException(String message) {
    super(message);
  }

}
