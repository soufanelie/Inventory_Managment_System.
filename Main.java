package app;

import ui.LoginFrame;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
// package app;
// import javax.swing.JFrame;
// import javax.swing.SwingUtilities;
// import model.FactoryController; // تأكد من استدعاء الباكج الصحيح
// import ui.*;
// public class TestMain {
//     public static void main(String[] args) {
//         SwingUtilities.invokeLater(() -> {
//             // 1. إضافة بيانات وهمية للتجربة
//             FactoryController.getInstance().addItem("Wood", "Raw", 50.0, 100, 10);
//             FactoryController.getInstance().addItem("Iron", "Raw", 120.0, 50, 5);

//             // 2. إنشاء نافذة مؤقتة
//             JFrame frame = new JFrame("Supervisor Test");
//             frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//             frame.setSize(800, 600);

//             // 3. وضع لوحتك فيها
//             frame.add(new SupervisorPanel());

//             frame.setVisible(true);
//         });
//     }
// }