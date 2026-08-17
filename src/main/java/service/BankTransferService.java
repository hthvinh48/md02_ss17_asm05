package service;

import util.ConnectionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BankTransferService {
    public boolean transferMoney(String fromAccount, String toAccount, double amount) throws SQLException {
        if (amount <= 0) {
            System.out.println("[CẢNH BÁO] Số tiền chuyển phải lớn hơn 0.");
            return false;
        }

        System.out.println("[TRANSACTION] Bắt đầu phiên giao dịch chuyển khoản...");
        try (Connection connection = ConnectionDB.getConnection()) {
            try {
                connection.setAutoCommit(false);

                int rowsAffectedWithdraw = 0;
                int rowsAffectedDeposit = 0;

                String senderAccountSQL = "SELECT 1 FROM bank_accounts WHERE account_number = ?";
                String receiverAccountSQL = "SELECT 1 FROM bank_accounts WHERE account_number = ?";

                try (
                        PreparedStatement senderAccount = connection.prepareStatement(senderAccountSQL);
                        PreparedStatement receiverAccount = connection.prepareStatement(receiverAccountSQL)
                ) {
                    senderAccount.setString(1, fromAccount);
                    receiverAccount.setString(1, toAccount);
                    try (
                            ResultSet rsSender = senderAccount.executeQuery();
                            ResultSet rsReceiver = receiverAccount.executeQuery()
                    ) {
                        if (!rsSender.next()) {
                            System.out.println(
                                    "[CẢNH BÁO] Phát hiện bất thường (Tài khoản gửi không tồn tại). Đang hoàn tác..."
                            );
                            connection.rollback();
                            return false;
                        }

                        if (!rsReceiver.next()) {
                            System.out.println(
                                    "[CẢNH BÁO] Phát hiện bất thường (Tài khoản nhận không tồn tại). Đang hoàn tác..."
                            );
                            connection.rollback();
                            return false;
                        }
                    }
                }

                String currentBalanceSQL = "SELECT balance FROM bank_accounts where account_number = ?";

                try (PreparedStatement preparedStatement = connection.prepareStatement(currentBalanceSQL)) {
                    preparedStatement.setString(1, fromAccount);
                    try (ResultSet resultSet = preparedStatement.executeQuery()) {
                        if (resultSet.next()) {
                            double balance = resultSet.getDouble("balance");

                            if (balance < amount) {
                                System.out.println("Insufficient balance");
                                connection.rollback();
                                return false;
                            }
                        }
                    }
                }

                String withdrawSQL = " UPDATE bank_accounts SET balance = balance - ? WHERE account_number = ?";

                try (PreparedStatement preparedStatement = connection.prepareStatement(withdrawSQL)) {
                    preparedStatement.setDouble(1, amount);
                    preparedStatement.setString(2, fromAccount);
                    rowsAffectedWithdraw = preparedStatement.executeUpdate();
                }

                String depositSQL = "UPDATE bank_accounts SET balance = balance + ? WHERE account_number = ?";

                try (PreparedStatement preparedStatement = connection.prepareStatement(depositSQL)) {
                    preparedStatement.setDouble(1, amount);
                    preparedStatement.setString(2, toAccount);
                    rowsAffectedDeposit = preparedStatement.executeUpdate();
                }

                if (rowsAffectedWithdraw == 1 && rowsAffectedDeposit == 1) {
                    connection.commit();
                    System.out.println(
                            "[COMMIT THÀNH CÔNG] Đã chuyển khoản " + amount + " VND từ " + fromAccount + " sang " + toAccount
                    );
                    return true;
                }

                connection.rollback();
                System.out.println("[ROLLBACK] Giao dịch không hoàn tất. Đã hoàn tác.");

                return false;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
