import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GamePanel extends JPanel {
    private List<Ball> balls;
    private boolean game_active = false; // 游戏是否进行中的标志
    private Timer game_timer;
    private int mouseX, mouseY;
    private final int MOUSE_SIZE = 20;
    private Random random;
    private ExecutorService executor; // 线程池，用于控制小球移动

    private long invincible_start_time; // 无敌开始时间
    private static final long INVINCIBLE_DURATION = 3000; // 3秒无敌时间（毫秒）
    private boolean is_invicible = false; // 是否处于无敌状态

    public GamePanel() {
        //初始化成员变量
        balls = new ArrayList<>();
        random = new Random();
        setBackground(Color.white);

        // 创建固定大小的线程池
        executor = Executors.newFixedThreadPool(50);

    }

    /**
     *  清理所有小球移动线程
     */
    public void clearALLThreads(){
        if(executor != null){
            executor.shutdown();
            executor = Executors.newFixedThreadPool(50);
        }
    }

    /**
     * 开始新游戏
     */
    public void startNewGame(int num_balls) {
        // 清理之前的游戏状态
        game_active = false;
        clearALLThreads();

        // 重置游戏状态
        game_active = true;
        balls.clear();

        // 设置透明光标，隐藏默认鼠标指针
        setCursor(getToolkit().createCustomCursor(
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB),
                new Point(0,0),
                "hidden"
        ));

        // 添加鼠标移动监听器
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (game_active) {
                    // 更新玩家方块位置
                    mouseX = e.getX();
                    mouseY = e.getY();

                    // 检查与屏幕边界的碰撞
                    if (mouseX <= MOUSE_SIZE / 2 || mouseX >= getWidth() - MOUSE_SIZE / 2 ||
                            mouseY <= MOUSE_SIZE / 2 || mouseY >= getHeight() - MOUSE_SIZE / 2
                    ){
                        endGame();
                        return;
                    }

                    // 重绘界面
                    repaint();
                }
            }
        });


        // 创建指定数量的小球
        for (int i = 0; i < num_balls; i++) {
            // 随机生成小球半径(15-25)
            int radius = 15 + random.nextInt(10);

            // 随机生成小球位置(确保不会在边界外生成)
            int x = radius + random.nextInt(getWidth() - 2 * radius);
            int y = radius + random.nextInt(getHeight() - 2 * radius);

            // 随机生成小球颜色
            Color color = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));

            // 随机生成小球速度(1-5)和方向
            double speed = 1 + random.nextDouble() * 4;
            double angle = random.nextDouble() * 2 * Math.PI;
            double vx = speed * Math.cos(angle);
            double vy = speed * Math.sin(angle);

            // 创建小球并添加到列表
            Ball ball = new Ball(x, y, radius, color, vx, vy);
            balls.add(ball);

            // 为每个小球创建一个移动线程
            executor.execute(new BallMovementTask(ball));
        }


        // 重绘界面
        repaint();

        // 启动无敌时间
        is_invicible = true;
        invincible_start_time = System.currentTimeMillis();

        // 添加无敌时间检查定时器
        new Timer(100,e -> {
            if(is_invicible && System.currentTimeMillis() - invincible_start_time > INVINCIBLE_DURATION){
                is_invicible = false;
                ((Timer)e.getSource()).stop();
            }
        }).start();
    }

    /**
     * 结束游戏
     */
    private void endGame() {
        game_active = false;
        executor.shutdown(); // 停止所有小球移动线程
    }

    /**
     * 获取游戏是否在进行中
     */
    public boolean isGameActive() {
        return game_active;
    }

    /**
     * 绘制游戏内容
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制所有小球
        for (Ball ball : balls) {
            ball.draw(g2);
        }

        // 绘制玩家方块(红色)
        g2.setColor(Color.RED);
        g2.fillRect(mouseX - MOUSE_SIZE/2, mouseY - MOUSE_SIZE/2, MOUSE_SIZE, MOUSE_SIZE);

        // 绘制无敌状态显示
        if (is_invicible){
            long remaining = INVINCIBLE_DURATION - (System.currentTimeMillis() - invincible_start_time);
            g2.setColor(new Color(255, 255, 0, 100));
            g2.fillRect(0,0, getWidth(), getHeight());
            g2.setColor(Color.BLACK);
            g2.setFont(new Font(null,Font.BOLD, 24));
            String text = "无敌时间剩余：" + (remaining / 1000 + 1) + "秒";
            // 计算文本的像素宽度，用于居中显示
            int text_width = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, getWidth() / 2 - getHeight() / 2, 50);
        }

    }

    /**
     *  检查玩家方块与指定小球是否碰撞
     *  @param ball 要检查的小球
     *  @return 是否碰撞
     */
    private boolean isCollidiing(Ball ball){
        // 如果处于无敌时间，不检测碰撞
        if(is_invicible){
            return false;
        }

        // 计算玩家方块与小球最小距离
        double coll_d = (ball.getRadius() + (double)MOUSE_SIZE / 2 - 1) *(ball.getRadius() + (double)MOUSE_SIZE / 2 - 1);

        // 计算距离平方
        double distanceX = ball.getX() - mouseX;
        double distanceY = ball.getY() - mouseY;
        double distanceSquared = distanceX * distanceX + distanceY * distanceY;
        /*
        if(coll_d < distanceSquared){
            System.out.println( ball.getX()+ "      " +ball.getY() +"     " + mouseX + "   " + mouseY);
        }
        */

        // 判断距离是否小于等于小球半径
        return coll_d >= distanceSquared;
    }

    /**
     *  小球移动任务类，实现Runnable 接口
     */
    private class BallMovementTask implements Runnable {
        private final Ball ball;

        public BallMovementTask(Ball ball) {
            this.ball = ball;
        }

        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted() && game_active) {
                try {
                    // 移动小球
                    ball.move();

                    // 小球边界反弹
                    if (ball.getX() - ball.getRadius() <= 0 ||
                            ball.getX() + ball.getRadius() >= getWidth()) {
                        ball.reverseX();
                    }

                    if (ball.getY() - ball.getRadius() <= 0 ||
                            ball.getY() + ball.getRadius() >= getHeight()) {
                        ball.reverseY();
                    }

                    // 检查碰撞
                    if(isCollidiing(ball)){
                        endGame();
                        return;
                    }

                    // 在EDT线程中重绘界面
                    SwingUtilities.invokeLater(() -> repaint());

                    // 控制刷新频率，约60FPS
                    Thread.sleep(16);
                }
                catch (InterruptedException e) {
                    // 线程被中断，结束运行
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
}

