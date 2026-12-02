package shop;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class ShopPanel extends JPanel implements ActionListener {
    private Image background; // 잡화점 배경 이미지
    private Runnable onExit; // 나가기 버튼 클릭 시 메인 맵으로 복귀하는 콜백
    private ImageIcon soldoutIcon = new ImageIcon("image/shop/soldout.png"); // 스킬 구매 완료 시 표시할 품절 아이콘
    
    // 아이템 보유 수량
    public static int[] itemCount = new int[12];

    // 메인 맵 복귀 콜백 등록
    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }

    // 잡화점 화면 갱신
    public void refreshShop() {
        coinLabel.setText("보유 코인: " + coinmanager.getCoin() + " G");

        speechLabel.setText("<html><center>어서 오라구~!<br>전투에 필요한 아이템을 골라봐!</center></html>");

        if (selectedIndex != -1) {
            itemButtons[selectedIndex].setBorderPainted(false);
        }

        selectedIndex = -1;
    }
    
    // 상점 UI 컴포넌트 배열 및 라벨
    private JButton[] itemButtons = new JButton[12]; // 12칸 상품 슬롯 투명 버튼
    private JLabel[] priceLabels = new JLabel[12]; // 각 슬롯 하단 가격 표시 라벨
    private JButton exitButton; // 나가기 버튼
    private JLabel coinLabel; // 우측 상단 보유 코인 라벨
    private JLabel speechLabel; // 좌측 큐만쥬 안내 말풍선 라벨

    private int selectedIndex = -1; // 1차 클릭으로 선택된 슬롯 인덱스 (-1: 선택 없음)
    
    // 특수 스킬 4종의 영구 구매 여부를 전역 공유하는 배열
    private static boolean[] purchasedSkills = new boolean[4];

    // 12개 상품 이름 배열 
    private String[] itemNames = {
        "피자만두", "술", "라멘", "파르페",
        "데미지 포션(하)", "데미지 포션(중)", "데미지 포션(상)", "데미지 포션(최상)",
        "특수 방어 스킬", "특수 공격 스킬", "군중 제어 스킬", "궁극기"
    };

    // 12개 상품 가격 배열
    private int[] itemPrices = {
        100, 300, 600, 1000,
        100, 300, 600, 1000,
        500, 800, 1000, 100000
    };

    // 1차 클릭 시 말풍선에 띄울 상품별 상세 효과 설명
    private String[] itemStats = {
        "따끈따끈한 피자만두<br><b>[전투 시 체력 +50 회복]</b>",
        "큐만쥬 특선 전통주<br><b>[전투 시 체력 +150 회복]</b>",
        "진한 국물의 차슈 라멘<br><b>[전투 시 체력 +300 회복]</b>",
        "달콤한 특제 딸기 파르페<br><b>[전투 시 체력 +500 회복]</b>",
        "기본 공격 강화약<br><b>[전투 시 공격력 +10]</b>",
        "중급 공격 강화약<br><b>[전투 시 공격력 +30]</b>",
        "상급 공격 강화약<br><b>[전투 시 공격력 +60]</b>",
        "최고급 공격 강화약<br><b>[전투 시 공격력 +100]</b>",
        "적의 특수 공격을 한 번 막아주는 특수한 방어 스킬!",
        "적의 어떠한 방어도 뚫어내는 특수한 공격 스킬!",
        "상대의 공격을 한 번 무마시키는 CC스킬!",
        "천상천하 유아독존(天上天下 唯我獨尊)"
    };

    // 잡화점 생성
    public ShopPanel(String backgroundPath) {
        this.background = new ImageIcon(backgroundPath).getImage();

        setPreferredSize(new Dimension(1280, 720));
        setLayout(null); // 절대 좌표 배치 사용

        // 우측 상단 보유 코인 표시
        coinLabel = new JLabel("보유 코인: " + coinmanager.getCoin() + " G", SwingConstants.RIGHT);
        coinLabel.setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 24));
        coinLabel.setForeground(new Color(60, 40, 20));
        coinLabel.setBounds(800, 15, 320, 32);
        add(coinLabel);

        // 왼쪽 밤만쥬 말풍선 안내창
        speechLabel = new JLabel("<html><center>어서 오라구~!<br>전투에 필요한 아이템을 골라봐!</center></html>", SwingConstants.CENTER);
        speechLabel.setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 18));
        speechLabel.setForeground(Color.BLACK);
        speechLabel.setBounds(95, 70, 420, 135);
        add(speechLabel);

        // 4열 3행(12칸) 투명 버튼 및 가격 라벨 생성
        int cols = 4;
        int startX = 665;
        int startY = 82;
        int gapX = 135;
        int gapY = 185;
        int btnW = 130;
        int btnH = 170;

        for (int i = 0; i < 12; i++) {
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
            priceLabels[i].setBounds(x, y + btnH - 5, btnW, 20);
            priceLabels[i].setFont(new Font("Apple SD Gothic Neo", Font.BOLD, 13));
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
    }

    // 버튼 클릭 시 반응
    @Override
    public void actionPerformed(ActionEvent e) {
        // 나가기 버튼 누를 시 메인 맵 복귀
        if (e.getSource() == exitButton) {
            if (onExit != null) {
                onExit.run();
            }
            return;
        }

        // 12개 아이템 버튼 중 클릭된 슬롯을 찾아 구매 처리 메서드 호출
        for (int i = 0; i < 12; i++) {
            if (e.getSource() == itemButtons[i]) {
                handleItemClick(i);
                break;
            }
        }
    }
    
    // 전투 시스템에서 해당 인덱스의 특수 스킬 습득 여부 조회
    public static boolean isSkillPurchased(int index) {
        return purchasedSkills[index];
    }

    // 아이템 구매 처리 
    private void handleItemClick(int index) {
        // 이미 구매한 스킬이면 중복 구매 무시
        if (index >= 8 && index <= 11) {
            if (purchasedSkills[index - 8]) {
                return;
            }
        }
    	
        // 처음 클릭한 아이템일 때 주황색 선택 테두리 표시 및 상세 정보 보기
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

        // 같은 아이템을 한 번 더 누르면 코인 차감 시도
        int price = itemPrices[index];
        String name = itemNames[index];

        // 보유 코인이 충분하면 코인 차감 및 구매 완료 처리
        if (coinmanager.spendCoin(price)) {
        	
        	itemCount[index]++;
        	
            coinLabel.setText("보유 코인: " + coinmanager.getCoin() + " G");
            speechLabel.setText("<html><center><b>[" + name + "]</b> 구매 완료!<br>남은 코인: " + coinmanager.getCoin() + " G</center></html>");
            
            // 특수 스킬 구매 시 습득 플래그 등록 및 품절 비활성화 처리
            if (index >= 8 && index <= 11) {
                purchasedSkills[index - 8] = true;

                itemButtons[index].setIcon(soldoutIcon);
                itemButtons[index].setDisabledIcon(soldoutIcon);
                itemButtons[index].setEnabled(false);
                itemButtons[index].setBorderPainted(false);
                selectedIndex = -1;
            }

        }
        // 코인이 부족하면 코인 부족 경고 띄우기
        else {
            speechLabel.setText("<html><center><font color='red'>코인이 부족하다구~!</font><br>(필요: " + price + " G / 보유: " + coinmanager.getCoin() + " G)</center></html>");
        }
    }
    
    // 배경 화면
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
    }
}