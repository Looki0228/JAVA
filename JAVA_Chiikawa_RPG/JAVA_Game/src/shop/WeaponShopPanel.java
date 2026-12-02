package shop;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class WeaponShopPanel extends JPanel implements ActionListener {
    private Image background; // 상점 배경 이미지
    private Runnable onExit; // 나가기 버튼 클릭 시 메인 맵으로 복귀하는 콜백
    
    // 아이템 보유 수량
    public static int[] itemCount = new int[8];

    // 메인 맵 복귀 콜백 등록
    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }
    
    // 무기상점 화면 갱신 
    public void refreshShop() {
        coinLabel.setText("보유 코인: " + coinmanager.getCoin() + " G");
        weedLabel.setText("보유 잡초: " + weedmanager.getWeed() + "개 (" + weedmanager.getCurrentTool() + ")");

        speechLabel.setText("<html><center>어서 오라구~!<br>무기랑 도구를 고르거나 잡초를 팔아봐!</center></html>");

        if (selectedIndex != -1) {
            itemButtons[selectedIndex].setBorderPainted(false);
        }

        selectedIndex = -1;
    }
    
    private ImageIcon soldoutIcon = new ImageIcon("image/shop/soldout.png"); // 구매 완료 품절 표시 아이콘

    // 상점 UI 배열 및 라벨
    private JButton[] itemButtons = new JButton[8]; // 8칸 상품 슬롯 투명 버튼
    private JLabel[] priceLabels = new JLabel[8]; // 각 슬롯 하단 가격 표시 라벨
    private JButton exitButton; // 나가기 버튼
    private JButton sellWeedButton; // 잡초 일괄 판매 버튼

    private JLabel coinLabel; // 우측 상단 보유 코인 라벨
    private JLabel weedLabel; // 우측 상단 보유 잡초 및 대표 도구 라벨
    private JLabel speechLabel; // 좌측 상점 주인 안내 말풍선 라벨

    private int selectedIndex = -1; // 1차 클릭으로 선택된 슬롯 인덱스 (-1: 선택 없음)
    private static int weaponBonus = 0; // 구매한 무기 중 최고 공격력 보너스 수치
    public static int getWeaponBonus() { return weaponBonus; } // 전투 시스템에서 무기 보너스 조회

    // 8개 상품 이름 배열 
    private String[] itemNames = {
        "분홍 사스마타", "파랑 사스마타", "쌍절곤", "칼",
        "토벌봉", "호미", "제초기", "트랙터"
    };

    // 8개 상품 가격 배열
    private int[] itemPrices = {
        300, 600, 1500, 3500,
        8000, 200, 1000, 10000
    };

    // 1차 클릭 시 말풍선에 띄울 상품별 상세 설명 및 능력치
    private String[] itemStats = {
        "치이카와의 기본 토벌 무기<br><b>[공격력 +15]</b>",
        "하치와레의 애용 토벌 무기<br><b>[공격력 +30]</b>",
        "근접 연타용 특제 쌍절곤<br><b>[공격력 +60]</b>",
        "예리하게 벼려낸 토벌용 검<br><b>[공격력 +120]</b>",
        "상위 랭커 전용 최강의 토벌봉<br><b>[공격력 +250]</b>",
        "잡초 뽑기 기본 농기구<br><b>[잡초 1회 채집량: 5개]</b>",
        "강력한 모터 회전식 제초기<br><b>[잡초 1회 채집량: 10개]</b>",
        "밭을 통째로 갈아엎는 대형 트랙터<br><b>[잡초 1회 채집량: 100개]</b>"
    };

    // 채집 도구 구매 시 적용할 1회 채집량 배열 
    private int[] toolPowers = {
        0, 0, 0, 0,
        0, 5, 10, 100
    };

    // 배경, 라벨, 8칸 상품 버튼, 나가기·잡초 판매 버튼 UI 구성
    public WeaponShopPanel(String backgroundPath) {
        this.background = new ImageIcon(backgroundPath).getImage();

        setPreferredSize(new Dimension(1280, 720));
        setLayout(null); // 절대 좌표 배치 사용

        // 우측 상단 보유 코인과 보유 잡초 표시 라벨 생성
        coinLabel = new JLabel("보유 코인: " + coinmanager.getCoin() + " G", SwingConstants.RIGHT);
        coinLabel.setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 22));
        coinLabel.setForeground(new Color(60, 40, 20));
        coinLabel.setBounds(880, 15, 340, 32);
        add(coinLabel);

        weedLabel = new JLabel("보유 잡초: " + weedmanager.getWeed() + "개 (" + weedmanager.getCurrentTool() + ")", SwingConstants.RIGHT);
        weedLabel.setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 17));
        weedLabel.setForeground(new Color(45, 110, 50));
        weedLabel.setBounds(880, 46, 340, 26);
        add(weedLabel);

        // 왼쪽 말풍선 안내창 
        speechLabel = new JLabel("<html><center>어서 오라구~!<br>무기랑 도구를 고르거나 잡초를 팔아봐!</center></html>", SwingConstants.CENTER);
        speechLabel.setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 18));
        speechLabel.setForeground(Color.BLACK);
        speechLabel.setBounds(95, 70, 420, 120);
        add(speechLabel);

        // 4열 2행 투명 상품 버튼 및 가격 라벨 배치
        int cols = 4;
        int startX = 655;
        int startY = 130;
        int gapX = 142;
        int gapY = 230;
        int btnW = 130;
        int btnH = 145;

        for (int i = 0; i < 8; i++) {
            int row = i / cols;
            int col = i % cols;

            int x = startX + (col * gapX);
            int y = startY + (row * gapY);

            itemButtons[i] = new JButton();
            itemButtons[i].setBounds(x, y, btnW, btnH);
            itemButtons[i].setOpaque(false);
            itemButtons[i].setContentAreaFilled(false);
            itemButtons[i].setBorderPainted(false);
            itemButtons[i].setFocusPainted(false);
            itemButtons[i].addActionListener(this);
            add(itemButtons[i]);

            priceLabels[i] = new JLabel(itemPrices[i] + " G", SwingConstants.CENTER);
            priceLabels[i].setBounds(x, y + btnH - 20, btnW, 20);
            priceLabels[i].setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 14));
            priceLabels[i].setForeground(new Color(180, 60, 40));
            add(priceLabels[i]);
        }

        // 좌측 상단 나가기 버튼
        exitButton = new JButton("나가기");
        exitButton.setBounds(30, 20, 100, 40);
        exitButton.setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 16));
        exitButton.setBackground(new Color(245, 235, 220));
        exitButton.setFocusPainted(false);
        exitButton.addActionListener(this);
        add(exitButton);

        // 잡초 일괄 판매 버튼
        sellWeedButton = new JButton("잡초 모두 판매 (개당 7G)");
        sellWeedButton.setBounds(145, 20, 220, 40);
        sellWeedButton.setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 15));
        sellWeedButton.setBackground(new Color(210, 240, 200));
        sellWeedButton.setForeground(new Color(30, 90, 35));
        sellWeedButton.setFocusPainted(false);
        sellWeedButton.addActionListener(this);
        add(sellWeedButton);
    }

    // 버튼 클릭 시 반응
    @Override
    public void actionPerformed(ActionEvent e) {
        // 나가기 버튼 클릭 시 메인 맵 복귀
        if (e.getSource() == exitButton) {
            if (onExit != null) {
                onExit.run();
            }
            return;
        }

        // 잡초 모두 판매 버튼 클릭 시 잡 일괄 판매 호출 및 결과 안내
        if (e.getSource() == sellWeedButton) {
            int count = weedmanager.getWeed();
            int earned = weedmanager.sellAllWeeds();

            if (earned > 0) {
                coinLabel.setText("보유 코인: " + coinmanager.getCoin() + " G");
                weedLabel.setText("보유 잡초: 0개 (" + weedmanager.getCurrentTool() + ")");
                speechLabel.setText("<html><center>잡초 <b>" + count + "개</b> 판매 완료!<br><font color='#2E7D32'><b>+" + earned + " G</b></font> 획득!</center></html>");
            } else {
                speechLabel.setText("<html><center><font color='red'>팔 잡초가 없다구~!</font><br>먼저 잡초를 뽑아와!</center></html>");
            }
            return;
        }

        // 8개 버튼 중 클릭된 슬롯을 찾아 구매 처리 메서드 호출
        for (int i = 0; i < 8; i++) {
            if (e.getSource() == itemButtons[i]) {
                handleItemClick(i);
                break;
            }
        }
    }

    // 아이템 구매 처
    private void handleItemClick(int index) {
        // 처음 클릭했거나 다른 아이템을 누른 경우 선택 테두리 표시 및 상세 스탯 안내
        if (selectedIndex != index) {
            if (selectedIndex != -1) {
                itemButtons[selectedIndex].setBorderPainted(false);
            }
            selectedIndex = index;

            itemButtons[index].setBorder(BorderFactory.createLineBorder(new Color(230, 110, 40), 3));
            itemButtons[index].setBorderPainted(true);

            speechLabel.setText("<html><center><font color='#2B547E'>[" + itemNames[index] + "]</font> (" + itemPrices[index] + " G)<br>"
                    + itemStats[index] + "<br><font color='#D35400'>▶ 한 번 더 클릭하면 구매!</font></center></html>");
            return;
        }
        
        // 같은 아이템을 한 번 더 누른 경우 코인 차감 시도
        int price = itemPrices[index];
        String name = itemNames[index];

        if (coinmanager.spendCoin(price)) {
        	
        	itemCount[index]++;
        	
        	// 코인이 충분하여 차감 성공 시 보유 코인 라벨 갱신
            coinLabel.setText("보유 코인: " + coinmanager.getCoin() + " G");
            
            // 무기 구매 시 최고 공격력 보너스 갱신
            if (index < 5) weaponBonus = Math.max(weaponBonus, new int[]{15,30,60,120,250}[index]);
            
            // 채집 도구 구매 시 잡의 채집 도구 업그레이드 호출 및 라벨 갱신
            if (toolPowers[index] > 0) {
                weedmanager.upgradeTool(name, toolPowers[index]);
                weedLabel.setText("보유 잡초: " + weedmanager.getWeed() + "개 (" + weedmanager.getCurrentTool() + ")");
            }

            speechLabel.setText("<html><center><b>[" + name + "]</b> 구매 완료!<br>남은 코인: " + coinmanager.getCoin() + " G</center></html>");

            // 구매 완료한 슬롯은 품절 아이콘 적용 및 버튼 비활성화
            itemButtons[index].setIcon(soldoutIcon);
            itemButtons[index].setDisabledIcon(soldoutIcon);
            itemButtons[index].setEnabled(false);
            itemButtons[index].setBorderPainted(false);
            selectedIndex = -1;
        } else {
            // 코인이 부족할 경우 경고 메시지 출력
            speechLabel.setText("<html><center><font color='red'>코인이 부족하다구~!</font><br>(필요: " + price + " G / 보유: " + coinmanager.getCoin() + " G)</center></html>");
        }
    }

    //배경 화면
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
    }
}