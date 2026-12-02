// JAVA 프로그래밍 - https://codereading101.github.io/JAVA/

// 소스파일 - https://github.com/CodeReading101/JAVA/blob/main/Chapter15/TopViewGameMain.java

import java.awt.*;
import javax.swing.*;

import move.TopViewObject;
import move.ViewPanel;
import shop.ShopPanel;
import battle.GameSystem;
import shop.WeaponShopPanel;

public class TopViewGameMain
{
	public static void main( String[] args )// 게임 시작
    {
        SwingUtilities.invokeLater(TopViewGameMain::createGame);
    }
	
	// 게임 초기화 및 화면 출력
    private static void createGame() {
    	// 이미지 경로
		final String imagePath = "image/imagebin/";
		
		final String[] backgroundPaths = {
				"image/mainmap.png",
				"image/shop/shop.png"
		};
		
		// 미로 맵을 2차원 배열로 초기화
		int[][] map = { 
				  { 1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,7,7,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,7,7,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,3,3,3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,6,6,6,0,3,3,3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,6,6,6,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,8,8,8,0,0,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,8,8,8,8,8,8,8,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,8,8,8,8,8,8,8,8,8,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,8,8,8,8,8,8,8,8,8,0,0,1 },
				  { 1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,8,8,8,8,0,0,0,0,0,1 },
				  { 1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1 },
				};
		
		// CardLayout 이용해서 화면 전환 시스템 생성
		CardLayout cardLayout = new CardLayout();
		JPanel container = new JPanel(cardLayout);
		
		// 플레이어 캐릭터 및 상점, 전투 시스템 생성
		TopViewObject player = new TopViewObject(map, 16, 10, imagePath);
		ShopPanel shopPanel = new ShopPanel(backgroundPaths[1]);
        WeaponShopPanel weaponShopPanel = new WeaponShopPanel("image/shop/WeaponShop.png");
        GameSystem gameSystem = new GameSystem(container, cardLayout, new String[][]{
        	{ "1", "야생의 세이렌이 나타났다!" },
            { "2", "네가 범인이지!" },
        	});

		// 특정 위치에 도착하면 맵이 바뀌도록
		ViewPanel viewPanel = new ViewPanel(player, backgroundPaths, 8, 5, () -> {
			// 잡화점
			shopPanel.refreshShop();
            cardLayout.show(container, "SHOP");
			shopPanel.requestFocusInWindow();
        }, () -> {
        	// 무기 상점
            weaponShopPanel.refreshShop();
            cardLayout.show(container, "WEAPON_SHOP");
        }, () -> { gameSystem.enter(false); cardLayout.show(container, "GAME"); },// 보스 전투
           () -> { gameSystem.enter(true); cardLayout.show(container, "WEED"); });// 잡뽑
		
		// CardLayout에 등록
		container.add(viewPanel, "VIEW");
		container.add(shopPanel, "SHOP");
        container.add(weaponShopPanel, "WEAPON_SHOP");
        container.add(gameSystem, "GAME");
        
        // 메인 맵으로 돌아가는 기능
        Runnable returnToMap = () -> {
            cardLayout.show(container, "VIEW");
            viewPanel.resumeView();
        };
        gameSystem.setOnExit(returnToMap);
        shopPanel.setOnExit(returnToMap);
        weaponShopPanel.setOnExit(returnToMap);
        
        // 게임 창 생성, 설정
		JFrame frame = new JFrame("JAVA");
		frame.getContentPane().add(container);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		
		// 메인 맵을 첫 화면으로 설정
		cardLayout.show(container, "VIEW");
		viewPanel.requestFocusInWindow();
	}
}


