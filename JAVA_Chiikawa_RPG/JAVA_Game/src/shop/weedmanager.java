package shop;

public class weedmanager {
    // 게임 전체에서 공유하는 잡초 및 채집 도구 정보
    private static int weed = 0; // 현재 보유 중인 잡초 개수
    private static int weedPower = 1; // 1회 채집량 (맨손 1, 호미 5, 제초기 10, 트랙터 100)
    private static final java.util.Set<Integer> ownedPowers = new java.util.HashSet<>(); // 구매 완료한 도구 채집량 목록
    private static String currentTool = "맨손"; // 현재 장착 중인 대표 도구 이름

    // 현재 보유 잡초 수량 및 장착 도구 조회
    public static int getWeed() {
        return weed; // 현재 보유 잡초 개수 반환
    }

    public static int getWeedPower() {
        return weedPower; // 현재 1회 채집량 반환
    }

    public static String getCurrentTool() {
        return currentTool; // 현재 대표 도구 이름 반환
    }

    // 잡초 채집
    public static void pullWeed() {
        weed += weedPower; // 대표 도구의 채집량만큼 보유 잡초 증가
    }

    //도구 보유 확인 및 지정 채집량 채집
    public static boolean hasTool(int power) {
        return power == 1 || ownedPowers.contains(power); // 맨손이거나 구매 목록에 있으면 true 반환
    }

    public static void pullWeed(int power) {
        if (hasTool(power)) weed += power; // 도구 보유 여부를 먼저 확인한 뒤 해당 채집량만큼 증가
    }

    // 채집 도구 업그레이드
    public static void upgradeTool(String toolName, int newPower) {
        ownedPowers.add(newPower); // 구매한 도구의 채집량을 보유 도구 목록에 추가
        if (newPower > weedPower) { // 기존 대표 도구보다 성능이 좋으면 대표 도구 교체
            currentTool = toolName;
            weedPower = newPower;
        }
    }

    // 잡초 일괄 판매
    public static int sellAllWeeds() {
        if (weed <= 0) {
            return 0; // 보유 잡초가 0개 이하이면 판매하지 않고 0 반환
        }
        int earned = weed * 7; // 보유 잡초가 있으면 개당 7G로 판매 금액 계산
        coinmanager.addCoin(earned); // 계산된 판매 금액을 coinmanager에 합산
        weed = 0; // 보유 잡초를 0으로 초기화
        return earned; // 획득한 판매 금액 반환
    }
}