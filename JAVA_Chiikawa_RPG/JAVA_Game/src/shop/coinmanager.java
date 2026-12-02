package shop;

public class coinmanager {
	//게임 전체에서 공유하는 보유 코인 
    private static int coin = 0;

    // 현재 보유 코인 조회
    public static int getCoin() {
        return coin;
    }

    // 코인 획득
    public static void addCoin(int amount) {
        if (amount > 0) {
            coin += amount;
        }
    }

    // 코인 사용
    public static boolean spendCoin(int price) {
        if (coin < price) {
            return false; // 잔액 부족 시 차감 없이 구매 실패 반환
        }
        coin -= price; // 보유 코인이 충분하면 상품 가격만큼 차감
        return true; // 구매 성공 반환
    }
}