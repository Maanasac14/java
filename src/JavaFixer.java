import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class JavaFixer extends JFrame {

    private JTextArea errorArea = new JTextArea("Paste Your Error Here", 9, 44);
    private JButton findButton = new JButton("Find Solution");
    private JTextArea solutionArea = new JTextArea("Solution Will Show Here", 9, 44);

    public JavaFixer() {
        setTitle("JavaFixer");
        setSize(560, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        errorArea.setLineWrap(true);
        solutionArea.setLineWrap(true);
        solutionArea.setEditable(false);

        add(new JScrollPane(errorArea));
        add(findButton);
        add(new JScrollPane(solutionArea));

        findButton.addActionListener(e -> findSolution());
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void findSolution() {
        String text = errorArea.getText().trim();
        String errorKey = null;

        if (text.contains("ArrayIndexOutOfBoundsException") || text.contains("OutOfBounds")) {
            errorKey = "ArrayIndexOutOfBoundsException";
        } else if (text.contains("NullReferenceException") || text.contains("NullPointerException") || text.contains("NullReference")) {
            errorKey = "NullReferenceException";
        }

        if (errorKey != null) {
            String sql = "SELECT solution_text FROM error_solutions WHERE error_name = ?";
            try (Connection con = DBConnection.getConnection()) {
                if (con != null) {
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, errorKey);
                        ResultSet rs = ps.executeQuery();
                        if (rs.next()) {
                            solutionArea.setText(rs.getString("solution_text"));
                            return;
                        }
                    }
                }
            } catch (SQLException ex) {
                System.out.println("Database query error: " + ex.getMessage());
            }
        }

        solutionArea.setText(AIService.getAISolution(text));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JavaFixer());
    }
}
