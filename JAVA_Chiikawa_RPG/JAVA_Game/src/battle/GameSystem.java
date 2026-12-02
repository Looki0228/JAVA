package battle;

import java.awt.*;
import shop.weedmanager;
import shop.WeaponShopPanel;
import shop.ShopPanel;
import java.awt.event.*;
import javax.swing.*;
import inventory.InventoryPanel;

public class GameSystem extends JPanel {

    private Runnable onExit;
    private boolean weedMode;
    private Container frame;
    private CardLayout cards;
    protected Image background;

    // 버튼
    private JButton button0, button1, button2, button3, button4;
    private JButton back;
    private InventoryPanel inventory;
    private JButton ultimateButton;

    // 스토리
    private String[][] story;

    // 스킬 페이지 ( 0 : 기본 화면 / 1 : 스킬 1, 2, 3 / 2 : 스킬 4, 5, 6 / 3 : 잡초뽑기 )
    private int skillPage = 0;
    
    // 전투 턴 카운트
    private int turnCount = 0;
    
    // 보스 배리어
    private boolean barrier = false;
    
    // 잠금 변수
    private int battleLock = 0;
    private int skill4Lock = 1;
    private int skill5Lock = 1;
    private int skill6Lock = 1;
    private int invenLock = 0;
    private int weedSkill2Lock = 1;
    private int weedSkill3Lock = 1;
    private int weedSkill4Lock = 1;
    private int escapeLock = 0;
    private int skillPageLock = 0;
    private int skill4Used = 0;
    private int skill5Used = 0;
    private int skill6Used = 0;
    private int skillConfirm = 0;
    private int ultimateLock = 1;
    private int ultimateUsed = 0;
    
    // 스킬 목록
    private String[] skills = {
        "베기", "막기", "찌르기",
        "특수 방어 스킬", "특수 공격 스킬", "군중 제어 스킬"
    };
    
    // 잡초 뽑기 스킬 목록
    private String[] weedskills = {
    	"맨손", "호미", "제초기", "트랙터"
    };
    
    // 플레이어 능력치 - CharacterStats.java에서 관리
    private CharacterStats CharacterStats = new CharacterStats();
    
    // 보스 능력치 - BossStats.java에서 관리
    private BossStats BossStats = new BossStats();
    
    // 음식 회복량
    private int[] foodHeal = {50, 150, 300, 500};

    // 포션 공격력 증가량
    private int[] potionAttack = {10, 30, 60, 100};

    // 포션 효과 지속시간
    private int[] potionEffect = new int[3];

    // 음식 이름
    private String[] foodNames = {
        "피자만두", "술", "라멘", "파르페"
    };

    // 포션 이름
    private String[] potionNames = {
        "데미지 포션(하)", "데미지 포션(중)",
        "데미지 포션(상)", "데미지 포션(최상)"
    };
    
    // 전투 종료 확인
    private boolean battleEnd = false;
    
    // 현재 턴 표시
    private JLabel turnLabel;

    // HP 표시
    private JLabel playerHPLabel, enemyHPLabel;
    
    // 현재 잡초 개수 표시
    private JLabel weedCountLabel;

    // 전투 패널 초기화
    public GameSystem(Container frame, CardLayout cards, String[][] stories) {
    	
    	background = new ImageIcon("image/battle/Battle.png").getImage();
    	
        this.frame = frame;
        this.cards = cards;
        this.story = stories;
        setPreferredSize(new Dimension(1280,720));

        // 행, 열로 나누지 않고 좌표로 설정하기 위함
        setLayout(null);
        
        // 현재 턴 표시
        turnLabel = new JLabel("현재 턴 : 1");
        turnLabel.setFont(new Font("굴림", Font.BOLD, 24));
        turnLabel.setBounds(70, 447, 500, 50);
        add(turnLabel);
        
        // 적 HP 표시
        enemyHPLabel = new JLabel();
        enemyHPLabel.setFont(new Font("굴림", Font.BOLD, 24));
        enemyHPLabel.setBounds(1027, 81, 260, 61);
        add(enemyHPLabel);

        // 플레이어 HP 표시
        playerHPLabel = new JLabel();
        playerHPLabel.setFont(new Font("굴림", Font.BOLD, 24));
        playerHPLabel.setBounds(15, 366, 500, 50);
        add(playerHPLabel);

        // HP 초기 표시
        updateHP();
        turnLabel.setVisible(false);
        
        // 잡초 보유량 표시
        weedCountLabel = new JLabel();
        weedCountLabel.setFont(new Font("굴림", Font.BOLD, 24));
        weedCountLabel.setBounds(70, 447, 500, 50);
        weedCountLabel.setText("현재 잡초 보유량 : " + weedmanager.getWeed() + "개");
        weedCountLabel.setVisible(false);
        add(weedCountLabel);

        // 왼쪽 스토리 버튼
        button0 = new JButton(stories[0][1]);
        button0.setFont(new Font("굴림", Font.BOLD, 24));
        button0.setBounds(70, 444, 708, 237);
        add(button0);
        button0.setHorizontalAlignment(JButton.LEFT);
        button0.setContentAreaFilled(false);
        button0.setFocusPainted(false);
        button0.setBorder(null);

        // 오른쪽 버튼
        button1 = new JButton("전투");
        button1.setBounds(810, 448, 204, 115);
        
        button2 = new JButton("인벤토리");
        button2.setBounds(1014, 448, 204, 115);
        
        button3 = new JButton("잡초뽑기");
        button3.setBounds(810, 563, 204, 115);
        
        button4 = new JButton("도망치기");
        button4.setBounds(1014, 563, 204, 115);

        // 버튼 add
        add(button1);
        add(button2);
        add(button3);
        add(button4);
        
        // 버튼 채우기, 테두리 삭제
        button1.setContentAreaFilled(false);
        button2.setContentAreaFilled(false);
        button3.setContentAreaFilled(false);
        button4.setContentAreaFilled(false);
        button1.setFocusPainted(false); 
        button2.setFocusPainted(false); 
        button3.setFocusPainted(false); 
        button4.setFocusPainted(false); 
        button1.setBorder(null);
        button2.setBorder(null);
        button3.setBorder(null);
        button4.setBorder(null);
        
        // 궁극기 버튼
        ultimateButton = new JButton("궁극기");
        ultimateButton.setBounds(958, 680, 115, 30);
        ultimateButton.setFont(new Font("굴림", Font.BOLD, 24));
        ultimateButton.setContentAreaFilled(false);
        ultimateButton.setFocusPainted(false);
        ultimateButton.setBorder(null);
        ultimateButton.setVisible(false);
        add(ultimateButton);
        
        // 돌아가기 버튼
        back = new JButton("맵으로 돌아가기");
        back.setBounds(20, 20, 160, 35);
        back.addActionListener(e -> { if (onExit != null) onExit.run(); });
        add(back);
        
        // 인벤 연결
        inventory = new InventoryPanel(this, () -> {
        	
        	button0.setVisible(!inventory.isOpen());
            button1.setVisible(!inventory.isOpen());
            button2.setVisible(!inventory.isOpen());
            button3.setVisible(!inventory.isOpen());
            button4.setVisible(!inventory.isOpen());

            inventory.getButton().setVisible(inventory.isOpen());

            repaint();
        });
        
        inventory.setBattle(this);

        add(inventory.getButton());
        inventory.getButton().setVisible(false);
        
        // 버튼 클릭 이벤트
        ClickListener click = new ClickListener();
        button1.addActionListener(click);
        button2.addActionListener(click);
        button3.addActionListener(click);
        button4.addActionListener(click);
        ultimateButton.addActionListener(click);
    }
    
    // 맵 복귀용
    public void setOnExit(Runnable onExit) {
    	this.onExit = onExit;
    }
    
    // 잡뽑, 전투 입장 설정
    public void enter(boolean weedMode) {
        this.weedMode = weedMode;// 잡뽑 모드인지 아닌지 확인
        back.setVisible(weedMode);// 잡뽑이면 돌아가기 버튼 표시
        CharacterStats = new CharacterStats();// 스탯 초기화
        BossStats = new BossStats();
        CharacterStats.playerAttack += WeaponShopPanel.getWeaponBonus();
        turnCount = 0; barrier = false; battleEnd = false;
        
        // 아래 코드들 포션, 스킬, 궁극기, 도구 잠금 설정
        potionEffect[0] = 0;
        potionEffect[1] = 0;
        potionEffect[2] = 0;
        
        weedSkill2Lock = weedmanager.hasTool(5) ? 0 : 1;
        weedSkill3Lock = weedmanager.hasTool(10) ? 0 : 1;
        weedSkill4Lock = weedmanager.hasTool(100) ? 0 : 1;
        
        skill4Lock = ShopPanel.isSkillPurchased(0) ? 0 : 1;
        skill5Lock = ShopPanel.isSkillPurchased(1) ? 0 : 1;
        skill6Lock = ShopPanel.isSkillPurchased(2) ? 0 : 1;
        
        ultimateLock = ShopPanel.isSkillPurchased(3) ? 0 : 1;
        
        skill4Used = 0;
        skill5Used = 0;
        skill6Used = 0;
        ultimateUsed = 0;
        skillConfirm = 0;
        
        turnLabel.setVisible(false);// 현재 턴 표시
        turnLabel.setText("현재 턴 : 1");

        playerHPLabel.setVisible(!weedMode);// 잡뽑 모드에서는 숨기기
        enemyHPLabel.setVisible(!weedMode);

        weedCountLabel.setVisible(weedMode);// 짭뽑이면 현재 잡초 보유량 표시
        background = new ImageIcon(weedMode ? "image/battle/weed.png" : "image/battle/Battle.png").getImage();
        
        showBattleMenu();
        
        button0.setText(weedMode ? "무엇을 사용하여 잡초를 뽑을까?" : story[0][1]);
        
        if (weedMode) {// 잡뽑이면 스킬 페이지 바꾸고, 잡초 보유량 표시
        	skillPage = 3; showWeedSkills(); weedCountLabel.setText("현재 잡초 보유량 : " + weedmanager.getWeed() + "개");
        }
        repaint();
    }
    
    // HP 표시 업데이트
    private void updateHP() {

        playerHPLabel.setText(
            "HP : " + CharacterStats.playerHP + " / " + CharacterStats.playerMaxHP
        );

        enemyHPLabel.setText(
            "HP : " + BossStats.enemyHP + " / " + BossStats.enemyMaxHP
        );
    }
    
    // 아이템 사용
    public void useItem(int index) {

        if (battleEnd || weedMode) {// 전투 모드가 아니거나 잡뽑일 때는 X
            return;
        }

        if (index < 0 || index >= 8) {// 버그 수정을 위한 인덱스 추가
            return;
        }

        if (ShopPanel.itemCount[index] <= 0) {// 상점에 있는 인덱스에 맞는 것만 사용 가능
            return;
        }

        // 아이템 보유 수량 감소
        ShopPanel.itemCount[index]--;

        // 인벤토리 수량 갱신 후 닫기
        inventory.getButton().doClick();

        // 아이템 사용 및 턴 진행
        attack(index + 7);
    }
    
    // 포션 효과 지속시간 감소
    private String updatePotionEffect() {

        String message = "";

        if (potionEffect[0] > 0) {

            CharacterStats.playerAttack -= potionEffect[0];

            message = "<br>포션 효과가 종료되었다!"
                    + "<br>공격력이 " + potionEffect[0]
                    + " 감소했다!"
                    + "<br>현재 공격력 : "
                    + CharacterStats.playerAttack;
        }
        
        // 포션 남은 지속 시간
        potionEffect[0] = potionEffect[1];
        potionEffect[1] = potionEffect[2];
        potionEffect[2] = 0;

        return message;
    }
    
    // 기본 전투 메뉴
    private void showBattleMenu() {

        skillPage = 0;
        
        ultimateButton.setVisible(false);// 궁극기 버튼 숨기기
        background = new ImageIcon(weedMode ? "image/battle/weed.png" : "image/battle/Battle.png").getImage();// 잡뽑 or 전투 메뉴 판단
        repaint();
        
        // 버튼 기본 텍스트(의미 없음)
        button1.setText("전투");
        button2.setText("인벤토리");
        button3.setText("보스 정보");
        button4.setText("도망치기");
    }

    //스킬 페이지
    private void showSkills() {
    	
    	// 궁극기가 있다면 ulitmate.png로 아니면 Battle을 background로 설정
    	if (ultimateLock == 0 && ultimateUsed == 0) {
    	    ultimateButton.setVisible(true);
    	    background = new ImageIcon("image/battle/ultimate.png").getImage();
    	}
    	else {
    	    ultimateButton.setVisible(false);
    	    background = new ImageIcon("image/battle/Battle.png").getImage();
    	}

    	repaint();

        int start = (skillPage - 1) * 3;
        
        // 스킬 보유 여부, 사용 여부에 따라 잠김 or 사용 완료로 표기
        if (skillPage == 2) {
            button1.setText(skill4Lock == 1 ? "[잠김]" : skill4Used == 1 ? "[사용 완료]" : skills[3]);
            button2.setText(skill5Lock == 1 ? "[잠김]" : skill5Used == 1 ? "[사용 완료]" : skills[4]);
            button3.setText(skill6Lock == 1 ? "[잠김]" : skill6Used == 1 ? "[사용 완료]" : skills[5]);
        }
        
        // 스킬 보유 중이면 이름 표시
        else {
            button1.setText(skills[start]);
            button2.setText(skills[start + 1]);
            button3.setText(skills[start + 2]);
        }
        
        if (skillPage == 1) {
            button4.setText("다음");
        }
        
        else {
            button4.setText("이전");
        }
    }
    
    // 전투 진행 관련
    private void attack(int skillNumber) {
    	
    	turnCount++;
        if (turnCount == 20) barrier = true;
        if (barrier && skillNumber == 5) barrier = false;

    	int damage = 0;
    	boolean defend = false;
    	String message = "";

    	// 베기 : 공격력 2배
    	if (skillNumber == 1) {
    		damage = CharacterStats.playerAttack * 2;
    		message = "스킬 베기 사용! " + damage + "의 피해를 입혔다!";
    	}

    	// 방어 : 적의 다음 공격 방어
    	else if (skillNumber == 2) {
    		defend = true;
    		message = "스킬 방어 사용! 적의 공격을 방어했다!";
    	}

    	// 찌르기 : 공격력 3배, 명중률 70%
    	else if (skillNumber == 3) {
    		if (Math.random() < 0.7) {
    			damage = CharacterStats.playerAttack * 3;
    			message = "스킬 찌르기 명중! " + damage + "의 피해를 입혔다!";
    		}
    		else {
    			message = "스킬 찌르기가 빗나갔다!";
    		}
    	}
    	
    	// 스킬 4
    	else if (skillNumber == 4) {
    		message = "특수 공격 사용!";
    	}
    	
    	// 스킬 5
    	else if (skillNumber == 5) {
    		message = "<html>스킬 5 사용!<br>보스의 배리어를 해제했다!</html>";
    	}
    	
    	// 스킬 6
    	else if (skillNumber == 6) {
    		message = "군중 제어 스킬 사용!";
    	}
    	
    	// 음식 사용
    	else if (skillNumber >= 7 && skillNumber <= 10) {

    	    int index = skillNumber - 7;
    	    int beforeHP = CharacterStats.playerHP;

    	    CharacterStats.playerHP += foodHeal[index];

    	    if (CharacterStats.playerHP > CharacterStats.playerMaxHP) {
    	        CharacterStats.playerHP = CharacterStats.playerMaxHP;
    	    }

    	    int heal = CharacterStats.playerHP - beforeHP;

    	    message = foodNames[index] + " 사용!"
    	            + "<br>체력을 " + heal + " 회복했다!";
    	}

    	// 포션 사용
    	else if (skillNumber >= 11 && skillNumber <= 14) {

    	    int index = skillNumber - 11;
    	    int increase = potionAttack[index];

    	    CharacterStats.playerAttack += increase;

    	    message = potionNames[index] + " 사용!"
    	            + "<br>다음 3턴 동안 공격력이 "
    	            + increase + " 증가한다!";
    	}
    	
    	// 궁극기 사용
    	else if (skillNumber == 15) {
    	    damage = 9999;
    	    message = "[天上天下 唯我獨尊]<br><br>" + damage + "의 피해를 입혔다!";
    	}
    	
    	// 배리어가 유지되는 동안 모든 공격 피해 무효
    	if (barrier) {
    	    damage = 0;

    	    if (skillNumber <= 6 || skillNumber == 15) {
    	        message = "배리어로 인해 공격이 무효화 되었다.";
    	    }

    	    // 21턴부터 체력 회복
    	    if (turnCount >= 21) {
    	        int heal = 1000;

    	        BossStats.enemyHP += heal;

    	        if (BossStats.enemyHP > BossStats.enemyMaxHP) {
    	            BossStats.enemyHP = BossStats.enemyMaxHP;
    	        }

    	        message += "<br>보스가 배리어의 효과로 체력을 회복했다!";
    	    }
    	}

    	// 플레이어 공격
    	BossStats.enemyHP = BossStats.enemyHP - damage;
    	
    	if (BossStats.enemyHP < 0) {
    		BossStats.enemyHP = 0;
    	}

    	updateHP();

    	// 보스 토벌
    	if (BossStats.enemyHP == 0) {
    		button0.setText("<html>" + message + "<br>적을 쓰러뜨렸다!</html>");
    	    battleEnd = true;
    	    if (skillNumber >= 11 && skillNumber <= 14) {
    	        potionEffect[2] += potionAttack[skillNumber - 11];
    	    }
    	    resetPotionEffect();
    	    showBattleMenu();
    	    return;
    	}

    	// 보스 특수 스킬 목록들
    	String bossSkill = "";
    	int requiredSkill = 0;

    	if (turnCount == 10) {
    	    bossSkill = "노래 부르기";
    	    requiredSkill = 4;
    	}
    	else if (turnCount == 30) {
    	    bossSkill = "덩굴 채찍";
    	    requiredSkill = 6;
    	}

    	// 20턴에는 일반 공격 대신 배리어 사용
    	if (turnCount == 20) {

    	    message += "<br>보스가 배리어를 사용했다!"
    	            + "<br>20~23턴 안에 배리어를 해제하세요!";

    	    if (!barrier) {
    	        message += "<br>배리어는 해제된 상태입니다.";
    	    }
    	}
    	
    	// 22턴까지 해제하지 못하면 폭발
    	else if (barrier && turnCount == 23) {

    	    int bossDamage = CharacterStats.playerMaxHP / 2;
    	    CharacterStats.playerHP -= bossDamage;

    	    barrier = false;

    	    message += "<br>배리어가 폭발했다! "
    	            + bossDamage + "의 피해를 입었다!";
    	}

    	// 10턴, 30턴 특수 공격
    	else if (requiredSkill != 0) {

    	    if (skillNumber == requiredSkill) {
    	        message += "<br>보스의 " + bossSkill + "을 무사히 막았다!";
    	    }
    	    else {
    	        int bossDamage = (CharacterStats.playerHP / 2) + 100;
    	        CharacterStats.playerHP -= bossDamage;

    	        message += "<br>보스의 " + bossSkill + "을 막지 못했다! "
    	                + bossDamage + "의 피해를 입었다!";
    	    }
    	}

    	// 나머지는 일반 공격
    	else {

    	    if (defend) {
    	        message += "<br>적의 공격을 막았다! 피해 0!";
    	    }
    	    else {
    	        CharacterStats.playerHP -= BossStats.enemyAttack;

    	        message += "<br>적의 반격! "
    	                + BossStats.enemyAttack + "의 피해를 입었다!";
    	    }
    	}
    	
    	// HP 0 이하면 -로 가지 않게 설정
    	if (CharacterStats.playerHP < 0) {
    		CharacterStats.playerHP = 0;
    	}

    	updateHP();

    	// 플레이어 HP가 0이면 전투 종료
    	if (CharacterStats.playerHP == 0) {
    	    button0.setText("적의 공격을 받고 쓰러졌다!");
    	    battleEnd = true;
    	    resetPotionEffect();
    	    showBattleMenu();
    	    return;
    	}

    	// 한 턴 종료
    	message += updatePotionEffect();

    	// 새로 사용한 포션 효과 등록
    	if (skillNumber >= 11 && skillNumber <= 14) {
    	    potionEffect[2] += potionAttack[skillNumber - 11];
    	}

    	button0.setText("<html>" + message + BossWarning() + "</html>");
    	showBattleMenu();
    	turnLabel.setVisible(true);
    	turnLabel.setText("현재 턴 : " + (turnCount + 1));
    }
    
    // 다음 특수 공격, 특수 방어 예고
    private String BossWarning() {
    	
    	int targetTurn;
    	int requiredSkill;
    	String attackName;
    	
    	if (barrier) {// 배리어 해지 경고
    	    return "<br>배리어 유지 중! 배리어 유지 중에 모든 대미지는 무효화됩니다!"
    	            + "<br>23턴까지 배리어를 해제하세요!";
    	}
    	
    	// 보스 특수 스킬 목록
    	if (turnCount < 10) {
    		targetTurn = 10;
    		attackName = "노래 부르기";
    		requiredSkill = 4;
    	}
    	
    	else if (turnCount < 20) {
    	    targetTurn = 20;
    	    attackName = "배리어";
    	    requiredSkill = 5;
    	}
    	
    	else if (turnCount < 30) {
    		targetTurn = 30;
    		attackName = "덩굴 채찍";
    		requiredSkill = 6;
    	}
    	
    	else {
    		return "";
    	}

    	// 보스 특수 스킬 경고 관련 ( 2턴 전부터 경고 )
    	int currentTurn = turnCount + 1;
    	int remaining = targetTurn - currentTurn;
    	
    	if (remaining == 0) {
    		return "<br>경고!!! 이번 턴에 보스가 " + attackName + " 스킬을 사용합니다!";
    	}

    	else if (remaining > 0 && remaining <= 2) {
    		return "<br>경고! " + targetTurn + "턴에 보스가 " + attackName + " 스킬을 사용합니다!<br>대비하세요!";
    	}
    	    return "";
    }
    
    // 포션 효과 제거
    private void resetPotionEffect() {

        CharacterStats.playerAttack -= potionEffect[0]
                + potionEffect[1]
                + potionEffect[2];

        potionEffect[0] = 0;
        potionEffect[1] = 0;
        potionEffect[2] = 0;
    }
    
    // 잡뽑 도구
    private void showWeedSkills() {
    	button1.setText(weedskills[0]);
    	button2.setText(weedSkill2Lock == 1 ? "[잠김]" : weedskills[1]);
    	button3.setText(weedSkill3Lock == 1 ? "[잠김]" : weedskills[2]);
    	button4.setText(weedSkill4Lock == 1 ? "[잠김]" : weedskills[3]);
    }


    // 버튼 클릭 이벤트
    private class ClickListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent event) {

            if (event.getSource() == button4 && skillPage == 0) {
                if (onExit != null) onExit.run();
                return;
            }
            // 전투가 종료되면 공격 불가능
            if (battleEnd) {
                return;
            }
            
            // 궁극기 사용
            if (event.getSource() == ultimateButton && (skillPage == 1 || skillPage == 2)) {
            	
            	if (ultimateLock == 1 || ultimateUsed == 1) {
                    return;
                }
            	
                ultimateUsed = 1;

                attack(15);
                return;
            }

            // 기본 화면에서 전투 클릭
            if (event.getSource() == button1 && skillPage == 0) {
            	if (battleLock == 0) {
            		skillPage = 1;
                    
                    updateHP();
                    turnLabel.setVisible(true);
                    
                    button0.setText(BossStats.enemyName + "와 싸울 스킬을 선택하세요.");
                    button0.setText("<html>" + BossStats.enemyName + "와 싸울 스킬을 선택하세요." + BossWarning() + "</html>");
                    showSkills();
            	}
            	else if (battleLock == 1) {
            		button0.setText("잠겨있습니다.");
            	}
                
            }
           
            // 기본 화면에서 인벤토리 클릭
            else if (event.getSource() == button2 && skillPage == 0) {

                if (invenLock == 0) {
                    inventory.getButton().doClick();
                }
                else if (invenLock == 1) {
                    button0.setText("아직 잠겨있습니다.");
                }
            }
            
            // 기본 화면에서 보스 정보 클릭
            else if (event.getSource() == button3 && skillPage == 0) {

                button0.setText("<html>보스 HP : 10,000 / 보스 기본 대미지 : 20<br>특수 공격 대미지 : 현재 체력의 50% + 100<br>배리어 폭발 대미지 : 최대 체력의 50%");
            }
            
            // 기본 화면에서 도망치기 클릭
            else if (event.getSource() == button4 && skillPage == 0) {

                if (turnCount >= 30) {
                    button0.setText("도망칠 수 없다.");
                }
                else if (escapeLock == 1) {
                    
                }
            }

            // 스킬 페이지 다음 / 이전
            else if (event.getSource() == button4 && (skillPage == 1 || skillPage == 2)) {

                skillConfirm = 0;

                if (skillPage == 1 && skillPageLock == 0) {
                    skillPage = 2;
                }
                else if (skillPage ==1 && skillPageLock == 1) {
                	button0.setText("아직 잠겨있습니다.");
                }
                else {
                    skillPage = 1;
                }

                showSkills();
            }

            // 스킬 선택 후 공격
            else if (skillPage == 1 || skillPage == 2) {

                int skillNumber = 0;
                
                // 스킬 번호 결정 ( skillPage가 1이면 skillNumber가 1, 2, 3 / 2이면 4, 5, 6
                if (event.getSource() == button1) {
                    skillNumber = (skillPage - 1) * 3 + 1;
                }
                else if (event.getSource() == button2) {
                    skillNumber = (skillPage - 1) * 3 + 2;
                }
                else if (event.getSource() == button3) {
                    skillNumber = (skillPage - 1) * 3 + 3;
                }

                if (skillNumber != 0) {

                    if ((skillNumber == 4 && skill4Lock == 1) || (skillNumber == 5 && skill5Lock == 1) || (skillNumber == 6 && skill6Lock == 1)) {
                        button0.setText("<html>아직 잠겨있는 스킬입니다.<br>잡화점에서 구매 후 사용할 수 있습니다.</html>");
                        return;
                    }

                    // 특수 스킬 재사용 방지
                    if ((skillNumber == 4 && skill4Used == 1) || (skillNumber == 5 && skill5Used == 1) || (skillNumber == 6 && skill6Used == 1)) {
                        button0.setText("<html>이미 사용한 스킬입니다.<br>한 전투당 한 번만 사용할 수 있습니다.</html>");
                        return;
                    }
                    
                    // 특수 스킬 사용 경고
                    int currentTurn = turnCount + 1;

                    if ((skillNumber == 4 && currentTurn != 10)
                        || (skillNumber == 5 && (currentTurn < 20 || currentTurn > 22))
                        || (skillNumber == 6 && currentTurn != 30)) {

                        if (skillConfirm != skillNumber) {
                            skillConfirm = skillNumber;
                            
                            // 특수 턴이 아닌 턴에 사용했을 때 경고
                            button0.setText("<html>이 스킬은 한 전투당 한 번만 사용할 수 있습니다.<br>정말 사용하시겠습니까?<br>사용하려면 해당 스킬을 한 번 더 누르세요.</html>");

                            return;
                        }
                    }

                    skillConfirm = 0;

                    // 특수 스킬 사용 처리
                    if (skillNumber == 4) {
                        skill4Used = 1;
                    }
                    else if (skillNumber == 5) {
                        skill5Used = 1;
                    }
                    else if (skillNumber == 6) {
                        skill6Used = 1;
                    }

                    attack(skillNumber);
                }
            }
            
            // 도구 관련 안내
            else if (skillPage == 3) {
            	int tool = 0;

                if (event.getSource() == button1) {
                    tool = 1;
                }
                else if (event.getSource() == button2) {
                	if (weedSkill2Lock == 1) {
                		button0.setText("<html>아직 잠겨있는 도구입니다.<br>무기 상점에서 구매하여 사용할 수 있습니다.</html>");
                		return;
                	}
                    tool = 2;
                }
                else if (event.getSource() == button3) {
                	if (weedSkill3Lock == 1) {
                		button0.setText("<html>아직 잠겨있는 도구입니다.<br>무기 상점에서 구매하여 사용할 수 있습니다.</html>");
                		return;
                	}
                	tool = 3;
                }
                else if (event.getSource() == button4) {
                	if (weedSkill4Lock == 1) {
                		button0.setText("<html>아직 잠겨있는 도구입니다.<br>무기 상점에서 구매하여 사용할 수 있습니다.</html>");
                		return;
                	}
                    tool = 4;
                }

                if (tool != 0) {

                    int before = weedmanager.getWeed();// 잡초 개수 관련

                    weedmanager.pullWeed(new int[]{1,5,10,100}[tool-1]);

                    int gained = weedmanager.getWeed() - before;// 얻은 잡초 개수 설정

                    button0.setText(weedskills[tool - 1] + "으로 잡초를 뽑아 " + gained + "개를 얻었다!");

                    weedCountLabel.setText("현재 잡초 보유량 : "
                            + weedmanager.getWeed() + "개");
                }
            }
        }
    }
    
    // 화면 출력
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);

        // 인벤토리 출력
        if (inventory.isOpen()) {
            g.drawImage(inventory.getBackgroundImage(), 0, 0, getWidth(), getHeight(), this);
        }
    }
}