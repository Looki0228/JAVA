package inventory;

import java.awt.*;
import javax.swing.*;
import shop.coinmanager;
import shop.weedmanager;
import shop.ShopPanel;
import shop.WeaponShopPanel;
import battle.GameSystem;

// 인벤토리 열기, 닫기 및 배경 관리
public class InventoryPanel {
    private boolean isInventoryopen = false;
    private final ImageIcon open = new ImageIcon("image/Inventory/Inventoryopen.png");
    private final ImageIcon close = new ImageIcon("image/Inventory/close.png");
    private Image background = new ImageIcon("image/Inventory/Inventory.png").getImage();
    
    // 버튼
    private final JButton button0;
    private JButton button1, button2, button3, button4, button5;
    private JButton backButton;
    private JLabel countLabel1, countLabel2, countLabel3, countLabel4, countLabel5;
    
    private int inventoryPage = 0;
    private GameSystem battle;
    
    // 잡초 및 코인 보유량 표시
    private JLabel weedLabel, coinLabel;

    public InventoryPanel(JPanel panel, Runnable onChange) {
    	// 인벤토리 열기 버튼
        button0 = new JButton(open);
        button0.setBounds(1154, 606, 110, 85);
        button0.setContentAreaFilled(false);
        button0.setFocusPainted(false);
        button0.setBorder(null);
                       
        // 인벤토리 버튼
        button1 = new JButton();
        button1.setBounds(220, 485, 164, 195);

        button2 = new JButton();
        button2.setBounds(394, 485, 164, 195);

        button3 = new JButton();
        button3.setBounds(568, 485, 164, 195);

        button4 = new JButton();
        button4.setBounds(742, 485, 164, 195);

        button5 = new JButton();
        button5.setBounds(916, 485, 164, 195);

        panel.add(button1);
        panel.add(button2);
        panel.add(button3);
        panel.add(button4);
        panel.add(button5);
        
        button1.setVisible(false);
        button2.setVisible(false);
        button3.setVisible(false);
        button4.setVisible(false);
        button5.setVisible(false);
        
        button1.setContentAreaFilled(false);
        button2.setContentAreaFilled(false);
        button3.setContentAreaFilled(false);
        button4.setContentAreaFilled(false);
        button5.setContentAreaFilled(false);
        button1.setFocusPainted(false);
        button2.setFocusPainted(false);
        button3.setFocusPainted(false);
        button4.setFocusPainted(false);
        button5.setFocusPainted(false);
        button1.setBorder(null);
        button2.setBorder(null);
        button3.setBorder(null);
        button4.setBorder(null);
        button5.setBorder(null);
        
        // 뒤로가기 버튼
        backButton = new JButton(new ImageIcon("image/Inventory/back.png"));
        backButton.setBounds(1154, 511, 110, 85);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setBorder(null);
        backButton.setVisible(false);
        panel.add(backButton);
        
        // 잡초 보유량 표시
        weedLabel = new JLabel();
        weedLabel.setFont(new Font("굴림", Font.BOLD, 36));
        weedLabel.setBounds(463, 434, 150, 45);
        weedLabel.setHorizontalAlignment(JLabel.RIGHT);
        weedLabel.setVisible(false);
        panel.add(weedLabel);

        // 코인 보유량 표시
        coinLabel = new JLabel();
        coinLabel.setFont(new Font("굴림", Font.BOLD, 36));
        coinLabel.setBounds(692, 434, 220, 45);
        coinLabel.setHorizontalAlignment(JLabel.RIGHT);
        coinLabel.setVisible(false);
        panel.add(coinLabel);
        
        // 아이템 보유 수량 표시
        countLabel1 = new JLabel();
        countLabel2 = new JLabel();
        countLabel3 = new JLabel();
        countLabel4 = new JLabel();

        countLabel1.setFont(new Font("굴림", Font.BOLD, 24));
        countLabel2.setFont(new Font("굴림", Font.BOLD, 24));
        countLabel3.setFont(new Font("굴림", Font.BOLD, 24));
        countLabel4.setFont(new Font("굴림", Font.BOLD, 24));

        countLabel1.setHorizontalAlignment(JLabel.RIGHT);
        countLabel2.setHorizontalAlignment(JLabel.RIGHT);
        countLabel3.setHorizontalAlignment(JLabel.RIGHT);
        countLabel4.setHorizontalAlignment(JLabel.RIGHT);

        countLabel1.setVisible(false);
        countLabel2.setVisible(false);
        countLabel3.setVisible(false);
        countLabel4.setVisible(false);

        panel.add(countLabel1);
        panel.add(countLabel2);
        panel.add(countLabel3);
        panel.add(countLabel4);
        
        countLabel5 = new JLabel();
        countLabel5.setFont(new Font("굴림", Font.BOLD, 24));
        countLabel5.setHorizontalAlignment(JLabel.RIGHT);
        countLabel5.setVisible(false);

        panel.add(countLabel5);
        
        // 버튼 리스너
        button0.addActionListener(event -> {
        	isInventoryopen = !isInventoryopen;
        	button0.setIcon(isInventoryopen ? close : open);

        	background = new ImageIcon("image/Inventory/Inventory.png").getImage();

            weedLabel.setText("" + weedmanager.getWeed());
            coinLabel.setText("" + coinmanager.getCoin());

            weedLabel.setVisible(isInventoryopen);
            coinLabel.setVisible(isInventoryopen);
            
            inventoryPage = 0;

            if (isInventoryopen) {
                setInventoryButtons(inventoryPage);
            }
            else {
                button1.setVisible(false);
                button2.setVisible(false);
                button3.setVisible(false);
                button4.setVisible(false);
                button5.setVisible(false);
            }
            
            backButton.setVisible(false);
            
            updateItemCount();
            onChange.run();
        });
        
        // 음식
        button1.addActionListener(event -> {
            if (inventoryPage == 0) {
                inventoryPage = 1;
                background = new ImageIcon("image/Inventory/food.png").getImage();
                setInventoryButtons(inventoryPage);
                backButton.setVisible(true);
            }
            else if (inventoryPage == 1) {
                useItem(0);
            }
            else if (inventoryPage == 2) {
                useItem(4);
            }

            onChange.run();
        });

        // 포션
        button2.addActionListener(event -> {
            if (inventoryPage == 0) {
                inventoryPage = 2;
                background = new ImageIcon("image/Inventory/potion.png").getImage();
                setInventoryButtons(inventoryPage);
                backButton.setVisible(true);
            }
            else if (inventoryPage == 1) {
                useItem(1);
            }
            else if (inventoryPage == 2) {
                useItem(5);
            }

            onChange.run();
        });

        // 잡뽑 도구
        button3.addActionListener(event -> {
            if (inventoryPage == 0) {
                inventoryPage = 3;
                background = new ImageIcon("image/Inventory/weed.png").getImage();
                setInventoryButtons(inventoryPage);
                backButton.setVisible(true);
            }
            else if (inventoryPage == 1) {
                useItem(2);
            }
            else if (inventoryPage == 2) {
                useItem(6);
            }

            onChange.run();
        });

        // 무기
        button4.addActionListener(event -> {
            if (inventoryPage == 0) {
                inventoryPage = 4;
                background = new ImageIcon("image/Inventory/weapon.png").getImage();
                setInventoryButtons(inventoryPage);
                backButton.setVisible(true);
            }
            else if (inventoryPage == 1) {
                useItem(3);
            }
            else if (inventoryPage == 2) {
                useItem(7);
            }

            onChange.run();
        });

        // 스킬
        button5.addActionListener(event -> {
            if (inventoryPage == 0) {
                inventoryPage = 5;
                background = new ImageIcon("image/Inventory/skill.png").getImage();
                setInventoryButtons(inventoryPage);
                backButton.setVisible(true);
                onChange.run();
            }
        });
        
        // 뒤로가기 
        backButton.addActionListener(event -> {
            inventoryPage = 0;
            background = new ImageIcon("image/Inventory/Inventory.png").getImage();
            setInventoryButtons(inventoryPage);
            backButton.setVisible(false);
            onChange.run();
        });
    }
    
    // 인벤토리 페이지별 버튼 배치
    private void setInventoryButtons(int page) {

        button1.setVisible(true);
        button2.setVisible(true);
        button3.setVisible(true);
        button4.setVisible(true);
        button5.setVisible(true);

        // 기본 인벤토리
        if (page == 0) {
            button1.setBounds(220, 485, 164, 195);
            button2.setBounds(394, 485, 164, 195);
            button3.setBounds(568, 485, 164, 195);
            button4.setBounds(742, 485, 164, 195);
            button5.setBounds(916, 485, 164, 195);
        }

        // 음식
        else if (page == 1) {
            button1.setBounds(220, 485, 208, 195);
            button2.setBounds(438, 485, 208, 195);
            button3.setBounds(656, 485, 208, 195);
            button4.setBounds(874, 485, 208, 195);
            button5.setVisible(false);
        }
        
        // 포션
        else if (page == 2) {
            button1.setBounds(220, 485, 208, 185);
            button2.setBounds(438, 485, 208, 195);
            button3.setBounds(656, 485, 208, 195);
            button4.setBounds(874, 485, 208, 195);
            button5.setVisible(false);
        }

        // 채집 도구
        else if (page == 3) {
            button1.setBounds(220, 485, 280, 195);
            button2.setBounds(510, 485, 280, 195);
            button3.setBounds(800, 485, 280, 195);
            button4.setVisible(false);
            button5.setVisible(false);
        }
        
        // 무기
        else if (page == 4) {
            button1.setBounds(220, 485, 164, 195);
            button2.setBounds(394, 485, 164, 195);
            button3.setBounds(568, 485, 164, 195);
            button4.setBounds(742, 485, 164, 195);
            button5.setBounds(916, 485, 164, 195);
        }
        
        // 스킬
        else if (page == 5) {
            button1.setBounds(220, 485, 208, 195);
            button2.setBounds(438, 485, 208, 195);
            button3.setBounds(656, 485, 208, 195);
            button4.setBounds(874, 485, 208, 195);
            button5.setVisible(false);
        }
        
        updateItemCount();
    }
    
    // 아이템 보유 수량 갱신
    private void updateItemCount() {

        countLabel1.setVisible(false);
        countLabel2.setVisible(false);
        countLabel3.setVisible(false);
        countLabel4.setVisible(false);
        countLabel5.setVisible(false);

        if (!isInventoryopen) {
            return;
        }

        // 음식
        if (inventoryPage == 1) {
            countLabel1.setText("" + ShopPanel.itemCount[0]);
            countLabel2.setText("" + ShopPanel.itemCount[1]);
            countLabel3.setText("" + ShopPanel.itemCount[2]);
            countLabel4.setText("" + ShopPanel.itemCount[3]);
        }

        // 포션
        else if (inventoryPage == 2) {
            countLabel1.setText("" + ShopPanel.itemCount[4]);
            countLabel2.setText("" + ShopPanel.itemCount[5]);
            countLabel3.setText("" + ShopPanel.itemCount[6]);
            countLabel4.setText("" + ShopPanel.itemCount[7]);
        }

        // 잡초 채집 도구
        else if (inventoryPage == 3) {
            countLabel1.setText("" + WeaponShopPanel.itemCount[5]);
            countLabel2.setText("" + WeaponShopPanel.itemCount[6]);
            countLabel3.setText("" + WeaponShopPanel.itemCount[7]);
        }

        // 무기
        else if (inventoryPage == 4) {
            countLabel1.setText("" + WeaponShopPanel.itemCount[0]);
            countLabel2.setText("" + WeaponShopPanel.itemCount[1]);
            countLabel3.setText("" + WeaponShopPanel.itemCount[2]);
            countLabel4.setText("" + WeaponShopPanel.itemCount[3]);
            countLabel5.setText("" + WeaponShopPanel.itemCount[4]);
        }

        // 스킬
        else if (inventoryPage == 5) {
            countLabel1.setText("" + ShopPanel.itemCount[8]);
            countLabel2.setText("" + ShopPanel.itemCount[9]);
            countLabel3.setText("" + ShopPanel.itemCount[10]);
            countLabel4.setText("" + ShopPanel.itemCount[11]);
        }

        else {
            return;
        }

        // 버튼 오른쪽 위에 수량 표시
        countLabel1.setBounds(button1.getX() + button1.getWidth() - 65, button1.getY() + button1.getHeight() - 40, 50, 30);
        countLabel2.setBounds(button2.getX() + button2.getWidth() - 65, button2.getY() + button2.getHeight() - 40, 50, 30);
        countLabel3.setBounds(button3.getX() + button3.getWidth() - 65, button3.getY() + button3.getHeight() - 40, 50, 30);
        countLabel4.setBounds(button4.getX() + button4.getWidth() - 65, button4.getY() + button4.getHeight() - 40, 50, 30);
        countLabel5.setBounds(button5.getX() + button5.getWidth() - 65, button5.getY() + button5.getHeight() - 40, 50, 30);

        countLabel1.setVisible(true);
        countLabel2.setVisible(true);
        countLabel3.setVisible(true);

        if (inventoryPage != 3) {
            countLabel4.setVisible(true);
        }

        if (inventoryPage == 4) {
            countLabel5.setVisible(true);
        }
    }
    
    // 전투 시스템 연결
    public void setBattle(GameSystem battle) {
        this.battle = battle;
    }

    // 아이템 사용
    private void useItem(int index) {

        if (battle == null) {
            return;
        }

        if (ShopPanel.itemCount[index] <= 0) {
            return;
        }

        battle.useItem(index);// battle에 index 전달
        updateItemCount();
    }
    
    // 인벤 열기 및 닫기
    public JButton getButton() {
        return button0;
    }
    
    // 인벤 열림 상태
    public boolean isOpen() {
        return isInventoryopen;
    }
    
    // 인벤토리 이미지
    public Image getBackgroundImage() {
        return background;
    }
}
