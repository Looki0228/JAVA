// JAVA 프로그래밍 - https://codereading101.github.io/JAVA/
// 소스파일 - https://github.com/CodeReading101/JAVA/blob/main/src/move/ViewPanel.java

package move;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import inventory.InventoryPanel;

// 뷰 패널
public class ViewPanel extends JPanel
{
	protected ObjectByKey character;
	protected Image background;
	private String[] backgroundPaths;

	protected Timer timer;
	
	//상점으로 들어가기 위한 코드
	protected int shopX, shopY;
	protected final Runnable onShopEnter;
    private final Runnable onWeaponShopEnter;
    private final Runnable onBattleEnter, onWeedEnter;
	private boolean movedToShop = false;
	
	// 인벤토리
	private final InventoryPanel inventory;

	public ViewPanel(ObjectByKey character, String[] backgroundPaths, int shopX, int shopY, Runnable onShopEnter, Runnable onWeaponShopEnter, Runnable onBattleEnter, Runnable onWeedEnter) {
        this.onBattleEnter = onBattleEnter; this.onWeedEnter = onWeedEnter;
		
		this.background = new ImageIcon(backgroundPaths[0]).getImage();
		
		//상점
		this.shopX = shopX;
		this.shopY = shopY;
		this.onShopEnter = onShopEnter;
        this.onWeaponShopEnter = onWeaponShopEnter;
		
		// 키리스너에 방향키로 이동하는 캐릭터를 등록
		this.character = character;
		addKeyListener( character );
		setFocusable( true );
		requestFocus();
		setPreferredSize( new Dimension( 1280, 720 ) );

		// 주기적으로 활성화되는 타이머 등록
		timer = new Timer( 100, new ActionListener() {
		                	@Override
		                	public void actionPerformed( ActionEvent event ) {
		                		update();
		                		repaint();
		                	}
		                });
		timer.start();
		
		setLayout(null);
		
		// 인벤토리 버튼 연결
		inventory = new InventoryPanel(this, () -> {
			repaint();
			requestFocusInWindow();
		});
		add(inventory.getButton());
	}
	

	public void resumeView() {
        if (character instanceof TopViewObject) {
            ((TopViewObject) character).exitShop();
        }
        movedToShop = false;
        timer.start();
        requestFocusInWindow();
        repaint();
    }

    // 최신 정보 업데이트
	protected void update() {
			if (movedToShop) {
				return;
			}
			if (!inventory.isOpen() && character != null) {
				character.move();

				if (character instanceof TopViewObject) {
					TopViewObject topViewChar = (TopViewObject) character;
					if (topViewChar.getActivity() != 0) {
                        movedToShop = true; timer.stop();
                        if (topViewChar.getActivity() == 7) onBattleEnter.run(); else onWeedEnter.run();
                    } else if (topViewChar.isEnteredWeaponShop()) {
                        movedToShop = true;
                        timer.stop();
                        onWeaponShopEnter.run();
                    } else if (topViewChar.isEnteredShop()) {
						movedToShop = true;
						if (timer != null) {
							timer.stop();
						}
						if (onShopEnter != null) {
							onShopEnter.run();
						}
					}
				}
			}
		}
	

	// 화면 출력
	@Override
	public void paintComponent(Graphics g) {
	    super.paintComponent(g);

	    // 메인 맵 배경 출력
	    if (background != null) {
	        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
	    }

	    // 인벤토리가 열려 있을 때
	    if (inventory.isOpen()) {
	        g.drawImage(inventory.getBackgroundImage(), 0, 0, getWidth(), getHeight(), this);
	    }

	    // 인벤토리가 닫혀 있을 때 캐릭터 출력
	    else if (character != null) {
	        character.paint(g);
	    }
	}
}


