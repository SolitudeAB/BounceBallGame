import javax.swing.*;

public class demo {
    public static void main(String[] args){
// 使用SwingUtilities.invokeLater确保GUI创建在事件分发线程中
        SwingUtilities.invokeLater(() -> {
            BounceBallGame game = new BounceBallGame();
            game.setVisible(true);
        });
    }
}
