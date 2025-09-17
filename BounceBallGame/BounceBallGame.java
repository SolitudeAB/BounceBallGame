import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BounceBallGame extends JFrame {
    private int FRAME_X = Toolkit.getDefaultToolkit().getScreenSize().width;
    private int FRAME_Y = Toolkit.getDefaultToolkit().getScreenSize().height;

    public BounceBallGame(){
        super("Bounce Ball Game");
        init();
    }

    void init(){
        setSize(800,600);
        setLayout(new BorderLayout());
        setResizable(false);
        //setLocation(FRAME_X, FRAME_Y);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initControlPanel();
        jp_game = new GamePanel();
        add(jp_contorl, BorderLayout.NORTH);
        add(jp_game, BorderLayout.CENTER);
    }
    /********************************中间控制控件********************************/
    private GamePanel jp_game;


    /********************************北面控制控件********************************/
    private JPanel jp_contorl = new JPanel();

    private JSpinner ballCountSpinner;
    private JButton startButton;
    private JLabel timeLable;
    private long startTime;


    private void initControlPanel() {
        ballCountSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1)); // 创建小球数量选择器(1-50)
        startButton = new JButton("开始游戏"); // 创建开始游戏按钮
        timeLable = new JLabel("时间: 0秒"); // 创建计时标签

        // 添加组件到控制面板
        jp_contorl.add(new JLabel("小球数量: "));
        jp_contorl.add(ballCountSpinner);
        jp_contorl.add(startButton);
        jp_contorl.add(timeLable);
        // 设置开始游戏按钮的事件监听
        startButton.addActionListener(e -> startGame());
    }

    /**
     * 开始游戏方法
     */
    private void startGame(){
        Point panelCenter = getCenterPointRelativeToWindow(jp_game, this);
        // 移动鼠标到该位置（相对于屏幕）
        Point windowLocation = this.getLocationOnScreen();
        int screenX = windowLocation.x + panelCenter.x;
        int screenY = windowLocation.y + panelCenter.y;
        try {
            Robot robot = new Robot();
            robot.mouseMove(screenX, screenY);
        } catch (AWTException ex) {
            ex.printStackTrace();
        }

        // 获取选择的小球数量
        int num_balls = (Integer) ballCountSpinner.getValue();

        // 通知游戏面板开始新游戏
        jp_game.startNewGame(num_balls);

        // 记录游戏开始时间
        startTime = System.currentTimeMillis();

        // 创建并启动计时器，每100毫秒更新一次时间显示
        Timer timer = new Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                long elapsedTime = (System.currentTimeMillis() - startTime) / 1000;
                if(jp_game.isGameActive()){
                    // 计算并显示已过时间
                    timeLable.setText("时间" + elapsedTime + "秒");
                }
                else{
                    // 游戏结束停止计时器
                    ((Timer)e.getSource()).stop();

                    // 显示游戏结束信息
                    JOptionPane.showMessageDialog(BounceBallGame.this,
                            "游戏结束！坚持时间：" + elapsedTime + "秒");
                }
            }
        });
        timer.start();
    }

    // 获取组件中心点相对于窗口的坐标
    private static Point getCenterPointRelativeToWindow(Component component, Window window){
        // 获取组件在屏幕上的位置
        Point location_in_window = component.getLocation();

        // 计算中心点
        int centerX = location_in_window.x + component.getWidth() / 2;
        int centerY = location_in_window.y + component.getHeight() / 2;

        return new Point(centerX,centerY);
    }
}
