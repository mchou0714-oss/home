package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import java.util.Random;
import java.time.LocalDate;
import system.WorkSystem;
import system.WorkSystem.WorkTask;

public class BunnyWindow extends JFrame {

    // 兔兔目前顯示的動畫狀態，統一由 setBunnyState() 切換圖片
    private enum BunnyState {
        IDLE, BLINK, HAPPY, SLEEPING, EATING, RUNNING, WORKING
    }

    private BunnyState bunnyState = BunnyState.IDLE;

    private void setBunnyState(BunnyState state) {
        if (state == null || bunnyLabel == null) {
            return;
        }

        bunnyState = state;

        switch (state) {
            case BLINK:
                bunnyLabel.setIcon(idleIcon);
                break;
            case HAPPY:
                bunnyLabel.setIcon(smileIcon);
                break;
            case SLEEPING:
                bunnyLabel.setIcon(sleepIcon);
                break;
            case EATING:
                bunnyLabel.setIcon(eatingIcon);
                break;
            case RUNNING:
            case WORKING:
                bunnyLabel.setIcon(runningIcon);
                break;
            case IDLE:
            default:
                bunnyLabel.setIcon(awakeIcon);
                break;
        }
    }

    private Point mouseOffset;
    private JLabel bunnyLabel;
    private boolean isSleeping = false;
    private boolean isEating = false;
    private int zzzOffset = 0;
    private Timer zzzTimer;

    // 兔兔圖片
    private ImageIcon awakeIcon;
    private ImageIcon idleIcon;
    private ImageIcon smileIcon;
    private ImageIcon sleepIcon;
    private ImageIcon eatingIcon;
    private ImageIcon runningIcon;

    // 計時器
    private Timer blinkTimer;
    private Timer blinkReturnTimer;
    private Timer smileTimer;
    private Timer activityTimer;
    private Timer actionReturnTimer;

    private boolean isHappy = false;
    private boolean isDoingAction = false;
    private boolean isDragging = false;

    //兔兔飢餓度
    private int hunger = 30;
    private Timer hungerTimer;
    private JMenuItem hungerStatusItem;

    // 兔兔心情值
    private int mood = 80;
    private JMenuItem moodStatusItem;

    // 兔兔親密度
    private int affection = 0;
    // 親密度顯示
    private JMenuItem affectionStatusItem;

    // 兔兔金幣
    private int coins = 0;
    private JMenuItem coinStatusItem;

    // 上次簽到日期
    private String lastSignInDate = "";

    // 連續簽到天數
    private int consecutiveSignInDays = 0;

    // 打工系統
    private final WorkSystem workSystem = new WorkSystem();
    private boolean isWorking = false;
    private Timer workTimer;
    private long workStartTime;
    private WorkTask currentWork;
    private JDialog workDialog;
    private JLabel workProgressLabel;
    private JProgressBar workProgressBar;
    private int completedWorkCount = 0;
    private String workHistory = "";

    // 食物庫存與生活紀錄
    private int carrotCount = 0;
    private int cookieCount = 0;
    private int heartCakeCount = 0;
    private String purchaseHistory = "";
    private String feedingHistory = "";

    // 每日任務進度
    private String dailyTaskDate = "";
    private int dailyPetCount = 0;
    private int dailyFeedCount = 0;
    private int dailyWorkCount = 0;
    private JMenuItem dailyTaskItem;

    private final Random random = new Random();

    // 讀取兔兔之前保存的數值
    private void loadData() {

        Properties properties = new Properties();
        File file = new File("bunny_data.properties");

        if (!file.exists()) {
            return;
        }

        try (FileInputStream input = new FileInputStream(file)) {

            properties.load(input);

            hunger = Math.max(0, Math.min(100,
                    Integer.parseInt(properties.getProperty("hunger", "30"))));

            mood = Math.max(0, Math.min(100,
                    Integer.parseInt(properties.getProperty("mood", "80"))));

            affection = Math.max(0, Math.min(100,
                    Integer.parseInt(properties.getProperty("affection", "0"))));

            coins = Math.max(0,
                    Integer.parseInt(properties.getProperty("coins", "0")));

            // 讀取上次簽到日期與連續簽到天數
            lastSignInDate = properties.getProperty("lastSignInDate", "");
            // 舊版保存檔沒有連續天數時，若曾簽到過就從第 1 天銜接
            consecutiveSignInDays = Math.max(0, Integer.parseInt(
                    properties.getProperty("consecutiveSignInDays",
                            lastSignInDate.isEmpty() ? "0" : "1")));
            completedWorkCount = Math.max(0, Integer.parseInt(properties.getProperty("completedWorkCount", "0")));
            workHistory = properties.getProperty("workHistory", "");
            carrotCount = Math.max(0, Integer.parseInt(properties.getProperty("carrotCount", "0")));
            cookieCount = Math.max(0, Integer.parseInt(properties.getProperty("cookieCount", "0")));
            heartCakeCount = Math.max(0, Integer.parseInt(properties.getProperty("heartCakeCount", "0")));
            purchaseHistory = properties.getProperty("purchaseHistory", "");
            feedingHistory = properties.getProperty("feedingHistory", "");
            dailyTaskDate = properties.getProperty("dailyTaskDate", "");
            dailyPetCount = Math.max(0, Integer.parseInt(properties.getProperty("dailyPetCount", "0")));
            dailyFeedCount = Math.max(0, Integer.parseInt(properties.getProperty("dailyFeedCount", "0")));
            dailyWorkCount = Math.max(0, Integer.parseInt(properties.getProperty("dailyWorkCount", "0")));

        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    // 保存兔兔目前的數值
    private void saveData() {

        Properties properties = new Properties();

        properties.setProperty("hunger", String.valueOf(hunger));
        properties.setProperty("mood", String.valueOf(mood));
        properties.setProperty("affection", String.valueOf(affection));
        properties.setProperty("coins", String.valueOf(coins));
        properties.setProperty("lastSignInDate", lastSignInDate);
        properties.setProperty("consecutiveSignInDays", String.valueOf(consecutiveSignInDays));
        properties.setProperty("completedWorkCount", String.valueOf(completedWorkCount));
        properties.setProperty("workHistory", workHistory);
        properties.setProperty("carrotCount", String.valueOf(carrotCount));
        properties.setProperty("cookieCount", String.valueOf(cookieCount));
        properties.setProperty("heartCakeCount", String.valueOf(heartCakeCount));
        properties.setProperty("purchaseHistory", purchaseHistory);
        properties.setProperty("feedingHistory", feedingHistory);
        properties.setProperty("dailyTaskDate", dailyTaskDate);
        properties.setProperty("dailyPetCount", String.valueOf(dailyPetCount));
        properties.setProperty("dailyFeedCount", String.valueOf(dailyFeedCount));
        properties.setProperty("dailyWorkCount", String.valueOf(dailyWorkCount));

        try (FileOutputStream output = new FileOutputStream("bunny_data.properties")) {

            properties.store(output, "Project Bunny Data");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public BunnyWindow() {

        // 視窗設定
        setTitle("Project Bunny");
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        setAlwaysOnTop(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 關閉視窗前保存資料
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e)
            {
                saveData();
            }
        });

        try {

            // 載入六張兔兔圖片
            awakeIcon = loadImage("assets/bunny_awake.png");
            idleIcon = loadImage("assets/bunny_idle.png");
            smileIcon = loadImage("assets/bunny_smile.png");
            sleepIcon = loadImage("assets/bunny_sleep.png");
            eatingIcon = loadImage("assets/bunny_eating_carrot.png");
            runningIcon = loadImage("assets/bunny_running.png");

            // 預設睜眼
            bunnyLabel = new BunnyLabel(awakeIcon);
            bunnyLabel.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            // 透明背景
            JPanel panel = new JPanel(new BorderLayout());
            panel.setOpaque(false);
            panel.add(bunnyLabel, BorderLayout.CENTER);

            setContentPane(panel);
            setSize(220, 220);

            // 右鍵互動選單
            JPopupMenu popupMenu = new JPopupMenu();

            // 顯示目前飢餓度
            hungerStatusItem = new JMenuItem("🥕 飢餓度：30 / 100");
            hungerStatusItem.setEnabled(false);

            // 顯示目前心情
            moodStatusItem = new JMenuItem("💕 心情值：80 / 100");
            moodStatusItem.setEnabled(false);

            affectionStatusItem = new JMenuItem("💗 親密度： 0 / 100 (初次見面) ");
            affectionStatusItem.setEnabled(false);

            // 顯示目前金幣
            coinStatusItem = new JMenuItem(" 【金幣】：0");
            coinStatusItem.setEnabled(false);

            // 讀取上次保存的數值
            loadData();
            resetDailyTasksIfNeeded();
            // 檢查每日簽到
            checkDailySignIn();

            popupMenu.add(hungerStatusItem);
            popupMenu.add(moodStatusItem);
            popupMenu.add(affectionStatusItem);
            popupMenu.add(coinStatusItem);
            popupMenu.addSeparator();

            updateHungerStatus();
            updateMoodStatus();
            updateAffectionStatus();
            updateCoinStatus();

            JMenuItem petItem = new JMenuItem("♡ 摸摸兔兔");
            JMenuItem feedItem = new JMenuItem("🥕 餵食紅蘿蔔");
            JMenuItem sleepItem = new JMenuItem("☾ 讓兔兔休息");
            JMenuItem workItem = new JMenuItem("🧺 讓兔兔去打工");
            JMenuItem shopItem = new JMenuItem("🛒 食物商店");
            JMenuItem bagItem = new JMenuItem("🎒 查看背包");
            dailyTaskItem = new JMenuItem("📋 每日任務");
            JMenuItem exitItem = new JMenuItem("✕ 關閉兔兔");

            popupMenu.add(petItem);
            popupMenu.add(feedItem);
            popupMenu.add(sleepItem);
            popupMenu.add(workItem);
            popupMenu.add(shopItem);
            popupMenu.add(bagItem);
            popupMenu.add(dailyTaskItem);
            popupMenu.addSeparator();
            popupMenu.add(exitItem);

            // 選單功能
            petItem.addActionListener(e -> showHappy());

            feedItem.addActionListener(e -> feedCarrotFromInventory());

            sleepItem.addActionListener(e -> startManualActivity(true));

            workItem.addActionListener(e -> showWorkSelection());
            shopItem.addActionListener(e -> showShop());
            bagItem.addActionListener(e -> showBackpack());
            dailyTaskItem.addActionListener(e -> showDailyTasks());

            exitItem.addActionListener(e -> {
                saveData();
                System.exit(0);
            });

            // 滑鼠事件
            MouseAdapter mouseListener = new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    // 右鍵：顯示互動選單
                    if (SwingUtilities.isRightMouseButton(e)) {
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                        return;
                    }

                    // 打工期間不允許拖曳，避免中斷工作狀態
                    if (isWorking) {
                        return;
                    }

                    // 只處理左鍵拖曳
                    if (!SwingUtilities.isLeftMouseButton(e)) {
                        return;
                    }

                    mouseOffset = e.getPoint();
                    isDragging = true;

                    // 暫停隨機活動
                    if (activityTimer != null) {
                        activityTimer.stop();
                    }

                    // 停止目前正在進行的活動
                    if (actionReturnTimer != null) {
                        actionReturnTimer.stop();
                    }

                    stopSleepEffect();
                    stopEatingEffect();
                    isDoingAction = false;
                }

                @Override
                public void mouseDragged(MouseEvent e) {

                    if (mouseOffset == null) {
                        return;
                    }

                    // 拖曳時顯示跑步姿勢
                    setBunnyState(BunnyState.RUNNING);

                    Point screenPoint = e.getLocationOnScreen();

                    setLocation(
                            screenPoint.x - mouseOffset.x,
                            screenPoint.y - mouseOffset.y
                    );
                }

                @Override
                public void mouseReleased(MouseEvent e) {

                    isDragging = false;

                    if (!isHappy && !isDoingAction) {
                        setBunnyState(BunnyState.IDLE);
                    }

                    // 重新安排隨機活動
                    scheduleNextActivity();
                }

                // 點擊兔兔
                @Override
                public void mouseClicked(MouseEvent e) {

                    // 只有左鍵點擊才會讓兔兔微笑
                    if (!SwingUtilities.isLeftMouseButton(e)) {
                        return;
                    }
                    showHappy();
                }
            };

            bunnyLabel.addMouseListener(mouseListener);
            bunnyLabel.addMouseMotionListener(mouseListener);

            // 自動眨眼計時器
            blinkTimer = new Timer(2000, event -> {

                if (!isHappy && !isDoingAction && !isDragging) {

                    // 閉眼
                    setBunnyState(BunnyState.BLINK);

                    if (blinkReturnTimer != null) {
                        blinkReturnTimer.stop();
                    }

                    // 200 毫秒後睜眼
                    blinkReturnTimer = new Timer(200, e -> {

                        if (!isHappy && !isDoingAction && !isDragging) {
                            setBunnyState(BunnyState.IDLE);
                        }

                        // 安排下一次眨眼
                        scheduleNextBlink();

                    });

                    blinkReturnTimer.setRepeats(false);
                    blinkReturnTimer.start();

                } else {

                    // 如果正在活動，就延後眨眼
                    scheduleNextBlink();

                }

            });

            blinkTimer.setRepeats(false);
            scheduleNextBlink();

            // 飢餓度每分鐘加 1 點
            hungerTimer = new Timer(60000, event -> {

                if (hunger < 100 ) {
                    hunger++;
                    updateHungerStatus();
                }
            });

            hungerTimer.start();

            // 自動活動計時器
            activityTimer = new Timer(9000, event -> {

                showRandomActivity();

            });

            // 隨機活動間隔
            scheduleNextActivity();

            // 初始位置
            setLocationRelativeTo(null);

        } catch (IOException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "找不到兔兔圖片，請確認 assets 資料夾！"
            );
        }
    }

    // 更新右鍵選單的飢餓度
    private void updateHungerStatus() {

        if (hungerStatusItem == null) {
            return;
        }

        String status = "";

        if (hunger >= 70) {
            status = " (肚子餓!) ";
        } else if (hunger >= 50) {
            status = " (有點餓) ";
        }

        hungerStatusItem.setText(
                "🥕 飢餓度：" + hunger + " / 100" + status
        );

        bunnyLabel.repaint();
    }

    // 調整兔兔心情值
    private void changeMood(int amount) {

        // 限制在 0 ~ 100
        mood = Math.max(0, Math.min(100, mood + amount));

        updateMoodStatus();
    }

    // 調整兔兔親密度
    private void changeAffection(int amount) {
        affection = Math.max(0, Math.min(100, affection + amount));
        updateAffectionStatus();
    }

    // 更新金幣顯示
    private void updateCoinStatus() {

        if (coinStatusItem == null) {
            return;
        }

        coinStatusItem.setText("【金幣】：" + coins);
    }

    // 每日簽到與連續簽到獎勵
    private void checkDailySignIn() {

        LocalDate today = LocalDate.now();
        String todayString = today.toString();

        // 今天已經簽到，不重複發放獎勵
        if (todayString.equals(lastSignInDate)) {
            return;
        }

        // 判斷是否連續簽到；中斷一天以上就重新從第 1 天開始
        if (!lastSignInDate.isEmpty()) {
            try {
                LocalDate lastDate = LocalDate.parse(lastSignInDate);
                if (lastDate.equals(today.minusDays(1))) {
                    consecutiveSignInDays++;
                } else {
                    consecutiveSignInDays = 1;
                }
            } catch (Exception e) {
                consecutiveSignInDays = 1;
            }
        } else {
            consecutiveSignInDays = 1;
        }

        // 每 7 天循環一次獎勵；連續天數本身會持續累計
        int signInDay = ((consecutiveSignInDays - 1) % 7) + 1;
        int reward;

        switch (signInDay) {
            case 1:
                reward = 10;
                break;
            case 2:
                reward = 12;
                break;
            case 3:
            case 4:
            case 5:
            case 6:
                reward = 15;
                break;
            case 7:
                reward = 30;
                break;
            default:
                reward = 10;
        }

        // 發放獎勵並記錄簽到日期
        coins += reward;
        lastSignInDate = todayString;

        updateCoinStatus();
        saveData();

        JOptionPane.showMessageDialog(
                this,
                "兔兔今天簽到成功！♡\n"
                        + "連續簽到第 " + consecutiveSignInDays + " 天！\n"
                        + "本輪第 " + signInDay + " 天獎勵\n"
                        + "獲得 " + reward + " 金幣 ♡",
                "每日簽到",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // 更新親密度顯示
    private void updateAffectionStatus() {
        String status;

        if (affection >= 80) {
            status = "最喜歡你 ♡";
        } else if (affection >= 60) {
            status = "非常親近";
        } else if (affection >= 40) {
            status = "好朋友";
        } else if (affection >= 20) {
            status = "認識你了";
        } else {
            status = "初次見面";
        }

        affectionStatusItem.setText(
                "💕 親密度：" + affection + " / 100（" + status + "）"
        );
    }

    // 更新右鍵選單的心情顯示
    private void updateMoodStatus() {

        if (moodStatusItem == null) {
            return;
        }

        String status = "";

        if (mood >= 70) {
            status = "（心情很好）";
        } else if (mood >= 40) {
            status = "（普通）";
        } else {
            status = "（心情低落）";
        }

        moodStatusItem.setText(
                "💕 心情值：" + mood + " / 100 " + status
        );
    }

    // 摸摸兔兔：開心微笑
    private void showHappy() {

        if (isWorking) return;

        recordDailyPet();
        isHappy = true;
        changeMood(10);
        changeAffection(3);
        isDoingAction = false;

        if (activityTimer != null) {
            activityTimer.stop();
        }

        if (actionReturnTimer != null) {
            actionReturnTimer.stop();
        }

        if (smileTimer != null) {
            smileTimer.stop();
        }

        if (blinkReturnTimer != null) {
            blinkReturnTimer.stop();
        }

        stopSleepEffect();
        stopEatingEffect();

        setBunnyState(BunnyState.HAPPY);

        smileTimer = new Timer(2000, e -> {

            isHappy = false;

            setBunnyState(BunnyState.IDLE);

            scheduleNextActivity();
            scheduleNextBlink();

        });

        smileTimer.setRepeats(false);
        smileTimer.start();
    }

    // 手動指定兔兔活動
// true = 睡覺，false = 吃紅蘿蔔
    private void startManualActivity(boolean sleep) {

        if (isWorking) return;

        isHappy = false;
        isDoingAction = true;

        if (activityTimer != null) {
            activityTimer.stop();
        }

        if (actionReturnTimer != null) {
            actionReturnTimer.stop();
        }

        if (smileTimer != null) {
            smileTimer.stop();
        }

        if (blinkReturnTimer != null) {
            blinkReturnTimer.stop();
        }

        stopSleepEffect();
        stopEatingEffect();

        int duration;

        if (sleep) {

            changeMood(3);
            changeAffection(1);
            setBunnyState(BunnyState.SLEEPING);

            startSleepEffect();

            // 睡覺 5～8 秒
            duration = 5000 + random.nextInt(3001);

        } else {

            // 餵食紅蘿蔔，降低飢餓度
            hunger = Math.max(0, hunger - 25);
            updateHungerStatus();
            changeMood(5);
            changeAffection(2);

            setBunnyState(BunnyState.EATING);
            startEatingEffect();

            // 吃東西 4～6 秒
            duration = 4000 + random.nextInt(2001);
        }

        actionReturnTimer = new Timer(duration, e -> {

            stopSleepEffect();
            stopEatingEffect();

            isDoingAction = false;

            setBunnyState(BunnyState.IDLE);

            scheduleNextActivity();
            scheduleNextBlink();

        });

        actionReturnTimer.setRepeats(false);
        actionReturnTimer.start();
    }

    // 每日任務：日期變更時只重置每日進度，不影響永久資料
    private void resetDailyTasksIfNeeded() {
        String today = LocalDate.now().toString();
        if (!today.equals(dailyTaskDate)) {
            dailyTaskDate = today;
            dailyPetCount = 0;
            dailyFeedCount = 0;
            dailyWorkCount = 0;
            saveData();
        }
        updateDailyTaskMenu();
    }

    private void recordDailyPet() {
        if (dailyPetCount < 3) {
            dailyPetCount++;
            if (dailyPetCount == 3) {
                coins += 5;
                updateCoinStatus();
                JOptionPane.showMessageDialog(this, "每日任務完成：摸摸兔兔 3 次！\n獲得 5 金幣 ♡", "任務完成", JOptionPane.INFORMATION_MESSAGE);
            }
            updateDailyTaskMenu();
            saveData();
        }
    }

    private void recordDailyFeed() {
        if (dailyFeedCount < 1) {
            dailyFeedCount = 1;
            coins += 5;
            updateCoinStatus();
            JOptionPane.showMessageDialog(this, "每日任務完成：餵食兔兔！\n獲得 5 金幣 ♡", "任務完成", JOptionPane.INFORMATION_MESSAGE);
            updateDailyTaskMenu();
        }
    }

    private void recordDailyWork() {
        if (dailyWorkCount < 1) {
            dailyWorkCount = 1;
            coins += 10;
            updateCoinStatus();
            JOptionPane.showMessageDialog(this, "每日任務完成：完成打工！\n獲得 10 金幣 ♡", "任務完成", JOptionPane.INFORMATION_MESSAGE);
            updateDailyTaskMenu();
        }
    }

    private void updateDailyTaskMenu() {
        if (dailyTaskItem != null) {
            dailyTaskItem.setText("📋 每日任務（" + dailyTaskCompletedCount() + "/3）");
        }
    }

    private int dailyTaskCompletedCount() {
        int count = 0;
        if (dailyPetCount >= 3) count++;
        if (dailyFeedCount >= 1) count++;
        if (dailyWorkCount >= 1) count++;
        return count;
    }

    private void showDailyTasks() {
        String petStatus = dailyPetCount >= 3 ? "已完成 ✓" : dailyPetCount + "/3 次";
        String feedStatus = dailyFeedCount >= 1 ? "已完成 ✓" : "0/1 次";
        String workStatus = dailyWorkCount >= 1 ? "已完成 ✓" : "0/1 次";
        String message = "今日任務（" + dailyTaskCompletedCount() + "/3）\n\n"
                + "摸摸兔兔：" + petStatus + "（獎勵 5 金幣）\n"
                + "餵食兔兔：" + feedStatus + "（獎勵 5 金幣）\n"
                + "完成打工：" + workStatus + "（獎勵 10 金幣）\n\n"
                + "任務每日重置，完成後自動發放獎勵。";
        JOptionPane.showMessageDialog(this, message, "兔兔每日任務", JOptionPane.INFORMATION_MESSAGE);
    }

    // 食物商店：購買食物並更新庫存
    private void showShop() {
        String[] choices = {
                "紅蘿蔔（5 金幣）— 飢餓度 -25",
                "小餅乾（10 金幣）— 飢餓度 -40",
                "愛心蛋糕（20 金幣）— 飢餓度 -50、心情 +10"
        };
        String selected = (String) JOptionPane.showInputDialog(
                this, "目前金幣：" + coins + "\n想買什麼給兔兔呢？", "兔兔食物商店",
                JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if (selected == null) return;

        int price;
        String itemName;
        if (selected.startsWith("紅蘿蔔")) {
            price = 5; itemName = "紅蘿蔔";
        } else if (selected.startsWith("小餅乾")) {
            price = 10; itemName = "小餅乾";
        } else {
            price = 20; itemName = "愛心蛋糕";
        }

        if (coins < price) {
            JOptionPane.showMessageDialog(this, "金幣不足喔！再讓兔兔打工賺一些吧。", "金幣不足", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "確定花費 " + price + " 金幣購買「" + itemName + "」嗎？",
                "確認購買", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        coins -= price;
        switch (itemName) {
            case "紅蘿蔔": carrotCount++; break;
            case "小餅乾": cookieCount++; break;
            case "愛心蛋糕": heartCakeCount++; break;
        }
        String record = LocalDate.now() + " 購買" + itemName + " -" + price;
        purchaseHistory = record + (purchaseHistory.isEmpty() ? "" : " | " + purchaseHistory);
        updateCoinStatus();
        saveData();
        JOptionPane.showMessageDialog(this, "購買成功！「" + itemName + "」已放進兔兔背包 ♡", "購買完成", JOptionPane.INFORMATION_MESSAGE);
    }

    // 查看背包並選擇要餵食的食物
    private void showBackpack() {
        String[] choices = {
                "紅蘿蔔 × " + carrotCount,
                "小餅乾 × " + cookieCount,
                "愛心蛋糕 × " + heartCakeCount
        };
        String selected = (String) JOptionPane.showInputDialog(
                this, "兔兔的食物庫存：\n選擇一種食物餵給兔兔。", "兔兔背包",
                JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if (selected == null) return;
        if (selected.startsWith("紅蘿蔔")) feedFood("紅蘿蔔");
        else if (selected.startsWith("小餅乾")) feedFood("小餅乾");
        else feedFood("愛心蛋糕");
    }

    private void feedCarrotFromInventory() {
        if (carrotCount <= 0) {
            JOptionPane.showMessageDialog(this, "背包裡沒有紅蘿蔔了！可以到食物商店購買喔。", "紅蘿蔔不足", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        feedFood("紅蘿蔔");
    }

    // 使用背包食物餵食兔兔
    private void feedFood(String itemName) {
        if (isWorking || isHappy || isDoingAction || isDragging) {
            JOptionPane.showMessageDialog(this, "兔兔現在還有事情要忙，等一下再餵牠吧！", "兔兔餵食", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (itemName.equals("紅蘿蔔") && carrotCount <= 0
                || itemName.equals("小餅乾") && cookieCount <= 0
                || itemName.equals("愛心蛋糕") && heartCakeCount <= 0) {
            JOptionPane.showMessageDialog(this, "這個食物已經吃完了，先去商店補貨吧！", "庫存不足", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int hungerReduction;
        if (itemName.equals("紅蘿蔔")) { carrotCount--; hungerReduction = 25; }
        else if (itemName.equals("小餅乾")) { cookieCount--; hungerReduction = 40; }
        else { heartCakeCount--; hungerReduction = 50; changeMood(10); }

        hunger = Math.max(0, hunger - hungerReduction);
        changeAffection(2);
        changeMood(itemName.equals("愛心蛋糕") ? 0 : 5);
        updateHungerStatus();

        String record = LocalDate.now() + " 餵食" + itemName;
        feedingHistory = record + (feedingHistory.isEmpty() ? "" : " | " + feedingHistory);
        recordDailyFeed();
        saveData();

        isHappy = false;
        isDoingAction = true;
        if (activityTimer != null) activityTimer.stop();
        if (actionReturnTimer != null) actionReturnTimer.stop();
        if (smileTimer != null) smileTimer.stop();
        if (blinkReturnTimer != null) blinkReturnTimer.stop();
        stopSleepEffect();
        stopEatingEffect();
        setBunnyState(BunnyState.EATING);
        startEatingEffect();
        actionReturnTimer = new Timer(4500, e -> {
            stopEatingEffect();
            isDoingAction = false;
            setBunnyState(BunnyState.IDLE);
            scheduleNextActivity();
            scheduleNextBlink();
        });
        actionReturnTimer.setRepeats(false);
        actionReturnTimer.start();
        JOptionPane.showMessageDialog(this, "兔兔吃掉了「" + itemName + "」！\n飢餓度降低 " + hungerReduction + " ♡", "餵食成功", JOptionPane.INFORMATION_MESSAGE);
    }

    // 顯示打工選單
    private void showWorkSelection() {
        if (isWorking || isHappy || isDoingAction || isDragging) {
            JOptionPane.showMessageDialog(this, "兔兔現在還有事情要忙，等一下再安排打工吧！", "兔兔打工", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        java.util.List<WorkTask> tasks = workSystem.getTasks();
        String[] choices = new String[tasks.size()];
        for (int i = 0; i < tasks.size(); i++) {
            WorkTask task = tasks.get(i);
            choices[i] = task.getName() + "（" + task.getDurationSeconds() + " 秒，" + task.getReward() + " 金幣）";
        }

        String selected = (String) JOptionPane.showInputDialog(
                this, "選擇兔兔今天要做的工作：", "兔兔打工",
                JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if (selected == null) return;

        for (int i = 0; i < tasks.size(); i++) {
            if (choices[i].equals(selected)) {
                startWork(tasks.get(i));
                return;
            }
        }
    }

    // 開始打工，進度視窗會顯示在桌面兔兔旁邊
    private void startWork(WorkTask task) {
        currentWork = task;
        isWorking = true;
        isDoingAction = true;
        isHappy = false;
        if (activityTimer != null) activityTimer.stop();
        if (actionReturnTimer != null) actionReturnTimer.stop();
        if (smileTimer != null) smileTimer.stop();
        if (blinkReturnTimer != null) blinkReturnTimer.stop();
        stopSleepEffect();
        stopEatingEffect();
        setBunnyState(BunnyState.WORKING);

        workDialog = new JDialog(this);
        workDialog.setTitle("兔兔正在打工");
        workDialog.setAlwaysOnTop(true);
        workDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        JPanel content = new JPanel();
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        workProgressLabel = new JLabel("兔兔正在「" + task.getName() + "」…");
        workProgressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        workProgressBar = new JProgressBar(0, 100);
        workProgressBar.setStringPainted(true);
        workProgressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton cancelButton = new JButton("取消工作");
        cancelButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        cancelButton.addActionListener(e -> cancelWork());
        content.add(workProgressLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(workProgressBar);
        content.add(Box.createVerticalStrut(10));
        content.add(cancelButton);
        workDialog.setContentPane(content);
        workDialog.pack();
        workDialog.setLocation(getX() + getWidth() - 10, getY() + 35);
        workDialog.setVisible(true);

        workStartTime = System.currentTimeMillis();
        workTimer = new Timer(200, e -> updateWorkProgress());
        workTimer.start();
    }

    private void updateWorkProgress() {
        if (!isWorking || currentWork == null) return;
        long elapsed = System.currentTimeMillis() - workStartTime;
        long total = currentWork.getDurationSeconds() * 1000L;
        int percent = (int) Math.min(100, elapsed * 100 / total);
        long remaining = Math.max(0, (total - elapsed + 999) / 1000);
        workProgressBar.setValue(percent);
        workProgressLabel.setText("兔兔正在「" + currentWork.getName() + "」… 剩餘 " + remaining + " 秒");
        if (elapsed >= total) finishWork();
    }

    private void finishWork() {
        if (!isWorking || currentWork == null) return;
        WorkTask finished = currentWork;
        stopWorkTimerAndDialog();
        coins += finished.getReward();
        completedWorkCount++;
        String record = LocalDate.now() + " " + finished.getName() + " +" + finished.getReward();
        workHistory = record + (workHistory.isEmpty() ? "" : " | " + workHistory);
        recordDailyWork();
        saveData();
        updateCoinStatus();
        isWorking = false;
        isDoingAction = false;
        currentWork = null;
        setBunnyState(BunnyState.HAPPY);
        JOptionPane.showMessageDialog(this,
                "兔兔完成「" + finished.getName() + "」！\n獲得 " + finished.getReward() + " 金幣 ♡",
                "打工完成", JOptionPane.INFORMATION_MESSAGE);
        setBunnyState(BunnyState.IDLE);
        scheduleNextActivity();
        scheduleNextBlink();
    }

    private void cancelWork() {
        if (!isWorking) return;
        stopWorkTimerAndDialog();
        isWorking = false;
        isDoingAction = false;
        currentWork = null;
        setBunnyState(BunnyState.IDLE);
        scheduleNextActivity();
        scheduleNextBlink();
        JOptionPane.showMessageDialog(this, "兔兔先休息一下，這次沒有獲得金幣喔！", "取消打工", JOptionPane.INFORMATION_MESSAGE);
    }

    private void stopWorkTimerAndDialog() {
        if (workTimer != null) workTimer.stop();
        if (workDialog != null) {
            workDialog.dispose();
            workDialog = null;
        }
    }

    // 安排下一次眨眼
    private void scheduleNextBlink() {

        if (blinkTimer == null) {
            return;
        }

        // 隨機等待 2～6 秒
        int delay = 2000 + random.nextInt(4001);

        blinkTimer.setInitialDelay(delay);
        blinkTimer.restart();
    }

    private void startSleepEffect() {

        isSleeping = true;
        zzzOffset = 0;

        if (zzzTimer != null) {
            zzzTimer.stop();
        }

        zzzTimer = new Timer(120, e -> {
            zzzOffset++;

            if (zzzOffset > 20) {
                zzzOffset = 0;
            }

            bunnyLabel.repaint();
        });

        zzzTimer.start();
    }

    private void stopSleepEffect() {

        isSleeping = false;

        if (zzzTimer != null) {
            zzzTimer.stop();
        }

        bunnyLabel.repaint();
    }

    // 開始吃紅蘿蔔特效
    private void startEatingEffect() {

        isEating = true;
        zzzOffset = 0;

        if (zzzTimer != null) {
            zzzTimer.stop();
        }

        zzzTimer = new Timer(120, e -> {

            zzzOffset++;

            if (zzzOffset > 20) {
                zzzOffset = 0;
            }

            bunnyLabel.repaint();
        });

        zzzTimer.start();
    }

    // 停止吃紅蘿蔔特效
    private void stopEatingEffect() {

        isEating = false;

        if (zzzTimer != null) {
            zzzTimer.stop();
        }

        bunnyLabel.repaint();
    }

    // 隨機活動
    private void showRandomActivity() {

        if (isHappy || isDoingAction || isDragging || isWorking) {
            scheduleNextActivity();
            return;
        }

        isDoingAction = true;

        if (blinkReturnTimer != null) {
            blinkReturnTimer.stop();
        }

        // 依照機率隨機選擇活動
        int action = random.nextInt(100);

        if (action < 45) {

            // 睡覺
            stopEatingEffect();
            setBunnyState(BunnyState.SLEEPING);
            startSleepEffect();

        } else if (action < 80) {

            // 吃紅蘿蔔
            stopSleepEffect();
            setBunnyState(BunnyState.EATING);
            startEatingEffect();

        } else {

            // 跑步
            stopSleepEffect();
            stopEatingEffect();
            setBunnyState(BunnyState.RUNNING);

        }

        // 不同活動有不同持續時間
        int duration;

        if (action < 45) {

            // 睡覺：5～8 秒
            duration = 5000 + random.nextInt(3001);

        } else if (action < 80) {

            // 吃紅蘿蔔：4～6 秒
            duration = 4000 + random.nextInt(2001);

        } else {

            // 跑步：2.5～4 秒
            duration = 2500 + random.nextInt(1501);

        }

        if (actionReturnTimer != null) {
            actionReturnTimer.stop();
        }

        actionReturnTimer = new Timer(duration, e -> {

            if (!isHappy) {

                stopSleepEffect();
                stopEatingEffect();

                isDoingAction = false;
                setBunnyState(BunnyState.IDLE);

                scheduleNextActivity();
            }

        });

        actionReturnTimer.setRepeats(false);
        actionReturnTimer.start();
    }

    // 安排下一次活動
    private void scheduleNextActivity() {

        if (activityTimer == null) {
            return;
        }

        // 7～14 秒隨機等待
        int delay = 7000 + random.nextInt(7001);

        activityTimer.setInitialDelay(delay);
        activityTimer.restart();
    }

    // 自訂兔兔圖片元件，負責繪製 Zzz
    private class BunnyLabel extends JLabel {

        public BunnyLabel(ImageIcon icon) {
            super(icon);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            // 睡覺時的 Zzz 和泡泡
            if (isSleeping) {

                g2.setFont(new Font("Arial", Font.BOLD, 22));
                g2.setColor(new Color(100, 150, 210));

                int x = 145;
                int y = 65 - zzzOffset;

                g2.drawString("Z", x, y);

                g2.setFont(new Font("Arial", Font.BOLD, 16));
                g2.drawString("z", x + 15, y + 13);

                g2.setFont(new Font("Arial", Font.BOLD, 11));
                g2.drawString("z", x + 27, y + 22);

                // 睡覺泡泡
                g2.setColor(new Color(180, 210, 240, 180));
                g2.fillOval(175, 45 - zzzOffset, 13, 13);
                g2.fillOval(180, 35 - zzzOffset, 8, 8);
            }

            // 飢餓時的提示泡泡
            if (hunger >= 70
                    && !isSleeping
                    && !isEating
                    && !isDragging
                    && !isDoingAction
                    && !isHappy) {

                // 泡泡背景
                g2.setColor(new Color(255, 245, 225, 230));

                g2.fillRoundRect(
                        25, 15, 155, 30, 18, 18
                );

                // 泡泡文字
                g2.setColor(new Color(130, 85, 65));

                g2.setFont(
                        new Font("Microsoft JhengHei", Font.BOLD, 13)
                );

                g2.drawString(
                        "想吃紅蘿蔔！",
                        43, 35
                );
            }

            // 心情低落時的提示泡泡
            if (mood < 40
                    && !isSleeping
                    && !isEating
                    && !isDragging
                    && !isDoingAction
                    && !isHappy) {

                // 泡泡背景
                g2.setColor(new Color(225, 230, 245, 235));

                g2.fillRoundRect(
                        35, 15, 145, 30, 18, 18
                );

                // 泡泡文字
                g2.setColor(new Color(95, 105, 140));

                g2.setFont(
                        new Font("Microsoft JhengHei", Font.BOLD, 13)
                );

                g2.drawString(
                        "有點寂寞...",
                        55, 35
                );
            }

            // 吃紅蘿蔔時的愛心
            if (isEating) {

                g2.setColor(new Color(255, 130, 170));

                g2.setFont(new Font("Arial", Font.BOLD, 22));
                g2.drawString("♥", 145, 75 - zzzOffset);

                g2.setFont(new Font("Arial", Font.BOLD, 16));
                g2.drawString("♥", 170, 95 - zzzOffset);
            }

            g2.dispose();
            }
        }

    // 圖片載入與等比例縮放
    private ImageIcon loadImage(String path)
            throws IOException {

        Image image = ImageIO.read(new File(path));

        if (image == null) {
            throw new IOException("圖片格式錯誤：" + path);
        }

        int originalWidth = image.getWidth(null);
        int originalHeight = image.getHeight(null);

        double scale = Math.min(
                220.0 / originalWidth,
                220.0 / originalHeight
        );

        int width = (int) (originalWidth * scale);
        int height = (int) (originalHeight * scale);

        Image scaledImage = image.getScaledInstance(
                width,
                height,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(scaledImage);
    }
}