import service.BankTransferService;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        BankTransferService transferService = new BankTransferService();

        System.out.println("==========================================================================");
        System.out.println("            HỆ THỐNG CHUYỂN KHOẢN AN TOÀN - RIKKEI DIGITAL BANK           ");
        System.out.println("==========================================================================");

        // Kịch bản 1: Chuyển khoản hợp lệ giữa 2 tài khoản
        transferService.transferMoney("10100010001", "10100019283", 5000000.00);

        System.out.println("--------------------------------------------------------------------------");

        // Kịch bản 2: Chuyển khoản đến số tài khoản không tồn tại (Kiểm chứng Rollback)
        transferService.transferMoney("10100019283", "99999999999_NON_EXIST", 500000.00);

        System.out.println("==========================================================================");
    }
}
