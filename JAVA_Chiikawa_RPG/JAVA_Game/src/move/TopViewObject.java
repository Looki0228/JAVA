

package move;

import java.awt.*;
import javax.swing.*;

// 탑 뷰 캐릭터
public class TopViewObject extends ObjectByKey
{
	protected int[][] map; // 
	
	//아래 3줄 코드처럼 이런식으로 맵 추가 할때 마다 배열 새로 선언
	
	protected Image[] image;
	protected final int  WALL = 1, PATH = 0,CHARACTER = 2,
			//아래는 맵에서 밟았을 때 다른 맵으로 이동하는 칸의 배열 숫자
			SHOP = 3, FIELD = 4, NOMAL = 5;
	
	//상점으로 들어가는 코드
	private boolean enteredShop = false;
    private boolean enteredWeaponShop = false;
    private int activity = 0;
    public int getActivity() { return activity; }
    public boolean isEnteredWeaponShop() { return enteredWeaponShop; }
    public void exitShop() {
        enteredShop = false;
        enteredWeaponShop = false;
        activity = 0;
        pressF = false;
        directionX = STOP;
        directionY = STOP;
    }
	public boolean isEnteredShop() {
		return enteredShop;
	}

	public TopViewObject( int[][] map, int x, int y, final String imagePath ) {
		super( imagePath+"character.png", x, y, 0, 0, map[0].length-1, map.length-1 );
		
		this.map = map;
	    
		this.image = new Image[9];
		this.image[CHARACTER] = new ImageIcon( imagePath + "character.png" ).getImage();
		
		//밟았을때 이동되는 특정 칸의 이미지 
        this.image[FIELD    ] = new ImageIcon( imagePath + "field.png" ).getImage();
		this.image[NOMAL    ] = new ImageIcon( imagePath + "battle_enter.png" ).getImage();
		
		
	}
	
	
	
	
	
	@Override
	public void move(int directionX, int directionY) {
		//nextX, nextY는 캐릭터가 다음에 갈 X좌표와 Y좌표 (현재 좌표 + 입력된 방향으로 이동하는 값)
	    int nextX = x + directionX;
	    int nextY = y + directionY;
         
	    //다음에 갈 Y좌표가 0보다 크면서 맵의 배열의 길이(세로길이)보다 작을때 &&
	    //다음에 갈 X좌표가 0보다 크면서 맵의 배열의 길이(가로길이)보다 작을때 == 배열 안에서만 움직인다(배열 끝으로 나가면 캐릭터가 안움직이는 버그가 있어서 배열 범위 벗어나지 못하게 함)
	    if (nextY >= 0 && nextY < map.length &&
	    	nextX >= 0 && nextX < map[0].length) {
	        super.move(directionX, directionY);
	    }
		
		
	    if (map[y][x] == SHOP && pressF)
	    {
	        enteredShop = true;
	        pressF = false;
	    }
	    else if ((map[y][x] == 7 || map[y][x] == 8) && pressF) {
	        activity = map[y][x];
	        pressF = false;
	    }
	    else if (map[y][x] == 6 && pressF) {
	        enteredWeaponShop = true;
	        pressF = false;
	    }
//		
	}

	
	// 캐릭터와 주변 맵을 출력(이거는 사이드뷰 오브젝트 코드에서 뗴서 온거
		@Override
		public void paint( Graphics g ){
			for( int y = 0; y < map.length; y++ ){
				for( int x = 0; x < map[0].length; x++ ){
					int index = WALL;
					if ( ( this.x == x ) && ( this.y == y ) )
						index = CHARACTER;
					else if ( ( minX <= x ) && ( x <= maxX ) && ( minY <= y ) && ( y <= maxY ) )
						index = map[y][x];
					g.drawImage( image[index], x*IMGSIZE, y*IMGSIZE, IMGSIZE, IMGSIZE, null );
				}
				
			}
		}


}


