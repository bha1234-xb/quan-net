package UI;

import javax.swing.*;
import java.awt.*;

public class OrderPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public OrderPanel() {
        setPreferredSize(new Dimension(300, 0));
        setLayout(new BorderLayout());

        JLabel title = new JLabel("HÓA ĐƠN");
        add(title, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        add(new JScrollPane(area), BorderLayout.CENTER);

        JButton thanhToan = new JButton("THANH TOÁN");
        add(thanhToan, BorderLayout.SOUTH);
    }
}