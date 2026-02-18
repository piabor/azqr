import com.piabor.azqr.AzQR;
import com.piabor.azqr.model.AzQRPayload;

public final class QuickStart {

  private static final String SAMPLE_QR =
      "3906MPV00240328774c6cfcfb149a79546c4f3fbea37210002010102122630000201031412346578901234040202"
          + "2720000205011012345678902816394653786234652836330010THISISABIC0108MPRQ-ATP020361337200"
          + "71012345678901102RT520458125303944540556.905502035702055802AZ5911My Merchant6004Baku61"
          + "06AZ100062460316My Merchant Baku0901B101012345678901103400630402B7";

  private QuickStart() {
  }

  public static void main(String[] args) {
    AzQRPayload payload = AzQR.decode(SAMPLE_QR);

    System.out.println("Decoded merchant name: " + payload.getMerchantName());
    System.out.println("Decoded city: " + payload.getMerchantCity());
    System.out.println("Decoded qrType: " + payload.getQrType());

    String reEncoded = AzQR.encode(payload);
    System.out.println("Re-encoded size: " + reEncoded.length());
    System.out.println("Has CRC tag 63: " + reEncoded.contains("6304"));
  }

}
