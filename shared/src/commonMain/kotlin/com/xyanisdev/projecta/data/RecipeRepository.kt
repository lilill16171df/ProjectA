package com.xyanisdev.projecta.data

import com.xyanisdev.projecta.domain.CookingStep
import com.xyanisdev.projecta.domain.Recipe
import com.xyanisdev.projecta.domain.RecipeIngredient
import com.xyanisdev.projecta.domain.Seasoning

interface RecipeRepository {
    val recipes: List<Recipe>
    fun find(id: String): Recipe? = recipes.find { it.id == id }
}

class MockRecipeRepository : RecipeRepository {
    override val recipes: List<Recipe> = MockRecipes
}

private fun need(name: String, grams: Int, flexible: Boolean = true) =
    RecipeIngredient(name, grams, flexible = flexible)

private fun extra(name: String, grams: Int) = RecipeIngredient(name, grams, optional = true)

private fun spoon(name: String, amount: Double) = Seasoning(name, amount, "큰술")
private fun tea(name: String, amount: Double) = Seasoning(name, amount, "작은술")
private fun water(ml: Int) = Seasoning("물", ml.toDouble(), "ml")

private fun step(
    title: String,
    instruction: String,
    vararg uses: String,
    minutes: Int? = null,
    onlyWith: List<String> = emptyList(),
) = CookingStep(title, instruction, uses.toList(), minutes?.times(60), onlyWith)

private const val WASH_BOARD = "생고기에 닿은 도마와 칼, 손은 바로 씻어요."
private const val TASTE = "맛을 보고 모자라면 소금을 조금 더해요."

// 양은 모두 1인분 기준이다. 재료와 양념은 처음 쓰는 단계의 uses에 한 번씩만 적는다.
private val MockRecipes = listOf(
    Recipe(
        "kimchi-fried-rice", "김치볶음밥", "애매하게 남은 밥과 김치, 자투리 채소까지 한 팬에", 20,
        listOf(
            need("밥", 210), need("김치", 100), extra("돼지고기", 60), extra("베이컨", 30),
            extra("양파", 40), extra("당근", 30), extra("대파", 20), extra("달걀", 50),
        ),
        listOf(spoon("식용유", 1.0), spoon("간장", 0.5), tea("참기름", 1.0)),
        listOf(
            step("김치와 채소 썰기", "김치는 1cm 폭으로 썰어요. 채소가 있으면 잘게 썰어요.", "김치", "양파", "당근", "대파"),
            step("고기 썰기", "고기를 잘게 썰어요. $WASH_BOARD", "돼지고기", "베이컨", onlyWith = listOf("돼지고기", "베이컨")),
            step("달걀프라이 하기", "달걀을 프라이해서 접시에 덜어둬요. 기름은 조금만 따로 써요.", "달걀", onlyWith = listOf("달걀"), minutes = 3),
            step("고기 익히기", "팬에 고기를 먼저 볶아요. 핏기가 없고 속까지 익어야 해요.", onlyWith = listOf("돼지고기", "베이컨"), minutes = 4),
            step("김치 볶기", "팬에 식용유를 두르고 김치와 간장, 썰어둔 채소를 넣어 국물이 졸아들 때까지 볶아요.", "식용유", "간장", minutes = 4),
            step("밥 볶기", "밥을 넣고 주걱을 세워 자르듯 풀면서 센 불에 볶아요. 불을 끄고 참기름을 둘러요.", "밥", "참기름", minutes = 3),
        ),
    ),
    Recipe(
        "doenjang-jjigae", "된장찌개", "남은 채소를 털어 넣기 좋은 기본 찌개", 25,
        listOf(
            need("두부", 100), need("애호박", 60), need("양파", 50),
            extra("감자", 70), extra("버섯", 40), extra("대파", 20),
        ),
        listOf(water(300), spoon("된장", 1.0), tea("다진 마늘", 1.0)),
        listOf(
            step("재료 썰기", "두부와 채소를 한입 크기로 썰고, 대파가 있으면 송송 썰어 따로 둬요.", "두부", "애호박", "양파", "감자", "버섯", "대파"),
            step("된장 풀기", "냄비에 물을 붓고 된장을 풀어 끓여요.", "물", "된장"),
            step("채소 끓이기", "대파와 두부를 뺀 채소를 모두 넣고 중불에서 푹 익혀요. 감자가 젓가락으로 쑥 들어가면 돼요.", minutes = 10),
            step("두부 넣고 마무리", "두부와 다진 마늘을 넣고 한소끔 더 끓인 뒤 대파를 올려요.", "다진 마늘", minutes = 3),
        ),
    ),
    Recipe(
        "braised-potatoes", "감자조림", "싹 나기 전에 감자를 한 번에 비우는 밑반찬", 25,
        listOf(need("감자", 200), extra("양파", 50), extra("당근", 30)),
        listOf(spoon("식용유", 0.5), water(120), spoon("간장", 1.5), spoon("설탕", 0.5), tea("참기름", 0.5)),
        listOf(
            step("손질하기", "감자는 싹과 초록 부분을 도려내고 2cm로 깍둑 썰어요. 나머지 채소도 같은 크기로 썰어요.", "감자", "양파", "당근"),
            step("겉면 익히기", "식용유를 두르고 감자 겉이 투명해질 때까지 중불에서 볶아요.", "식용유", minutes = 4),
            step("조리기", "물, 간장, 설탕을 넣고 중약불에서 뚜껑을 덮어 조려요.", "물", "간장", "설탕", minutes = 12),
            step("윤기 내기", "뚜껑을 열고 국물이 자작해질 때까지 졸인 뒤 참기름을 둘러요.", "참기름", minutes = 3),
        ),
    ),
    Recipe(
        "rolled-omelette", "자투리 채소 달걀말이", "조금씩 남은 채소를 다져 넣는 반찬", 15,
        listOf(need("달걀", 150), extra("당근", 20), extra("양파", 20), extra("대파", 20), extra("치즈", 20)),
        listOf(tea("소금", 0.25), spoon("식용유", 1.0)),
        listOf(
            step("달걀물 만들기", "채소가 있으면 아주 잘게 다져 달걀, 소금과 함께 풀어요.", "달걀", "당근", "양파", "대파", "소금"),
            step("첫 겹 부치기", "식용유를 두른 팬에 약불로 달걀물 ⅓을 붓고, 윗면이 반쯤 익으면 치즈가 있을 때 올려 말아요.", "식용유", "치즈"),
            step("겹쳐 말기", "남은 달걀물을 두 번에 나눠 부으며 이어서 말아요. 속까지 익도록 약불을 유지해요.", minutes = 4),
            step("모양 잡아 썰기", "불을 끄고 잠시 식힌 뒤 도톰하게 썰어요.", minutes = 2),
        ),
    ),
    Recipe(
        "spicy-pork", "제육볶음", "고기와 채소를 매콤하게 한 번에", 20,
        listOf(need("돼지고기", 180), need("양파", 70), extra("양배추", 60), extra("당근", 30), extra("대파", 20)),
        listOf(spoon("고추장", 1.0), spoon("간장", 1.0), spoon("설탕", 0.5), spoon("다진 마늘", 0.5), spoon("식용유", 0.5)),
        listOf(
            step("채소 썰기", "채소를 먼저 먹기 좋은 크기로 썰어 따로 둬요.", "양파", "양배추", "당근", "대파"),
            step("고기 재우기", "고기를 한입 크기로 썰어 고추장, 간장, 설탕, 다진 마늘에 버무려요. $WASH_BOARD", "돼지고기", "고추장", "간장", "설탕", "다진 마늘", minutes = 10),
            step("고기 볶기", "식용유를 두르고 센 불에서 고기를 볶아요. 두꺼운 조각을 갈라 속까지 익었는지 확인해요.", "식용유", minutes = 6),
            step("채소 넣고 볶기", "채소를 모두 넣고 숨이 살짝 죽을 때까지 볶아요.", minutes = 3),
        ),
    ),
    Recipe(
        "soybean-sprout-soup", "콩나물국", "빨리 시드는 콩나물을 시원하게", 15,
        listOf(need("콩나물", 100), extra("대파", 20)),
        listOf(water(450), tea("다진 마늘", 1.0), tea("소금", 0.5), tea("국간장", 1.0)),
        listOf(
            step("씻기", "콩나물을 흐르는 물에 씻고, 대파가 있으면 송송 썰어요.", "콩나물", "대파"),
            step("끓이기", "물과 콩나물을 넣고 뚜껑을 연 채로 끓여요. 끓기 시작하면 타이머를 켜요.", "물", minutes = 7),
            step("간하기", "다진 마늘, 국간장, 소금으로 간하고, 대파가 있으면 넣어 조금 더 끓여요.", "다진 마늘", "국간장", "소금", minutes = 2),
        ),
    ),
    Recipe(
        "tomato-egg", "토마토달걀볶음", "무른 토마토일수록 맛있는 한 접시", 10,
        listOf(need("토마토", 200), need("달걀", 100), extra("대파", 20)),
        listOf(spoon("식용유", 1.0), tea("소금", 0.5), tea("설탕", 0.5)),
        listOf(
            step("준비하기", "토마토는 한입 크기로 썰고 달걀은 소금을 넣어 풀어요. 대파가 있으면 송송 썰어요.", "토마토", "달걀", "소금", "대파"),
            step("달걀 익히기", "식용유를 두르고 달걀을 크게 저어 익힌 뒤 접시에 덜어둬요.", "식용유", minutes = 1),
            step("토마토 볶기", "같은 팬에 토마토와 설탕을 넣고 (대파가 있으면 함께) 즙이 나올 때까지 볶아요.", "설탕", minutes = 3),
            step("합치기", "달걀을 다시 넣고 가볍게 섞어 바로 담아요."),
        ),
    ),
    Recipe(
        "spicy-chicken-stew", "닭볶음탕", "감자와 채소까지 든든하게 비우는 메인", 45,
        listOf(need("닭고기", 250), need("감자", 120), need("양파", 60), extra("당근", 40), extra("대파", 20)),
        listOf(water(250), spoon("고추장", 1.0), spoon("고춧가루", 1.0), spoon("간장", 1.5), spoon("설탕", 0.5), spoon("다진 마늘", 0.5)),
        listOf(
            step("채소 썰기", "닭보다 채소를 먼저 큼직하게 썰어요.", "감자", "양파", "당근", "대파"),
            step("닭 데치기", "닭고기를 끓는 물에 데치고 건져요. 데친 물은 버려요. 생닭은 씻지 말고, 닿은 그릇과 손을 바로 씻어요.", "닭고기", minutes = 3),
            step("양념 넣고 끓이기", "냄비에 닭고기와 물, 양념을 모두 넣고 중불에 올려요. 끓기 시작하면 타이머를 켜요.", "물", "고추장", "고춧가루", "간장", "설탕", "다진 마늘", minutes = 15),
            step("채소 넣고 익히기", "대파를 뺀 채소를 넣고 끓여요. 가장 두꺼운 조각의 육즙이 맑고, 온도계가 있으면 속이 75℃를 넘어야 다 익은 거예요.", minutes = 15),
            step("마무리", "대파가 있으면 넣고 국물이 걸쭉해질 때까지 졸여요.", minutes = 3),
        ),
    ),
    Recipe(
        "tuna-kimchi-stew", "참치김치찌개", "신김치와 캔 하나로 끓이는 찌개", 25,
        listOf(need("김치", 150), need("참치캔", 100), extra("두부", 80), extra("양파", 40), extra("대파", 20)),
        listOf(water(300), tea("설탕", 0.5), tea("다진 마늘", 1.0)),
        listOf(
            step("재료 썰기", "김치와 나머지 재료를 한입 크기로 썰어요.", "김치", "두부", "양파", "대파"),
            step("김치 볶기", "냄비에 참치캔의 기름만 먼저 붓고 김치와 설탕을 볶아요.", "설탕", minutes = 4),
            step("끓이기", "물을 붓고 양파가 있으면 넣어요. 끓기 시작하면 타이머를 켜고 중불로 줄여요.", "물", minutes = 12),
            step("마무리", "참치와 다진 마늘을 넣고, 두부와 대파가 있으면 올려 더 끓여요.", "참치캔", "다진 마늘", minutes = 4),
        ),
    ),
    Recipe(
        "fish-cake-stir-fry", "어묵볶음", "뜯어놓은 어묵을 끝내는 밑반찬", 12,
        listOf(need("어묵", 100), extra("양파", 40), extra("당근", 20), extra("양배추", 40)),
        listOf(spoon("식용유", 0.5), spoon("간장", 1.0), spoon("올리고당", 0.5)),
        listOf(
            step("썰기", "어묵과 채소를 비슷한 두께로 길게 썰어요.", "어묵", "양파", "당근", "양배추"),
            step("볶기", "식용유를 두르고 단단한 채소부터 볶다가 어묵을 넣어요.", "식용유", minutes = 4),
            step("양념하기", "간장과 올리고당을 넣고 윤기가 돌 때까지 볶아요.", "간장", "올리고당", minutes = 2),
        ),
    ),
    Recipe(
        "tomato-spaghetti", "토마토 스파게티", "토마토와 냉장고 속 채소로 만드는 소스", 25,
        listOf(need("스파게티면", 100), need("토마토", 200), extra("양파", 50), extra("버섯", 40), extra("베이컨", 30), extra("시금치", 40)),
        listOf(water(1000), spoon("소금", 0.5), spoon("식용유", 1.5), spoon("다진 마늘", 0.5)),
        listOf(
            step("재료 썰기", "토마토는 잘게, 나머지는 먹기 좋게 썰어요.", "토마토", "양파", "버섯", "베이컨", "시금치"),
            step("소스 만들기", "식용유에 다진 마늘을 볶다가 시금치를 뺀 재료를 넣고 뭉근하게 끓여요.", "식용유", "다진 마늘", minutes = 10),
            step("면 삶기", "끓는 물에 소금을 넣고 면을 삶아요. 시간은 포장지에 적힌 대로 맞춰요. 면수 한 국자는 남겨둬요.", "스파게티면", "물", "소금", minutes = 9),
            step("버무리기", "소스에 면과 면수를 넣고, 시금치가 있으면 함께 넣어 버무려요. $TASTE", minutes = 1),
        ),
    ),
    Recipe(
        "beef-radish-soup", "소고기뭇국", "한 토막 남은 무로 끓이는 맑은 국", 35,
        listOf(need("소고기", 80), need("무", 150), extra("대파", 20)),
        listOf(spoon("참기름", 0.5), water(500), spoon("국간장", 1.0), tea("다진 마늘", 1.0)),
        listOf(
            step("썰기", "무는 얇게 나박 썰고 대파가 있으면 송송 썰어요. 소고기는 마지막에 한입 크기로 썰어요. $WASH_BOARD", "무", "소고기", "대파"),
            step("볶기", "냄비에 참기름을 두르고 소고기와 무를 볶아요.", "참기름", minutes = 4),
            step("끓이기", "물을 붓고, 끓기 시작하면 타이머를 켜요. 거품을 걷으며 무가 투명해질 때까지 끓여요.", "물", minutes = 20),
            step("간하기", "국간장과 다진 마늘로 간하고 대파가 있으면 넣어요. $TASTE", "국간장", "다진 마늘", minutes = 2),
        ),
    ),
    Recipe(
        "seasoned-spinach", "시금치나물", "숨 죽기 전에 한 단을 비우는 나물", 10,
        listOf(need("시금치", 125)),
        listOf(water(800), tea("소금", 0.5), tea("국간장", 1.0), tea("참기름", 1.0)),
        listOf(
            step("다듬기", "시금치 뿌리의 흙을 씻고 큰 포기는 갈라요.", "시금치"),
            step("데치기", "끓는 물에 소금을 넣고 시금치를 짧게 데쳐요.", "물", "소금", minutes = 1),
            step("무치기", "찬물에 헹궈 물기를 꼭 짠 뒤 국간장과 참기름에 무쳐요.", "국간장", "참기름"),
        ),
    ),
    Recipe(
        "cucumber-salad", "오이무침", "불 없이 바로 만드는 반찬", 10,
        listOf(need("오이", 150), extra("양파", 30)),
        listOf(tea("소금", 0.5), tea("고춧가루", 1.5), spoon("식초", 1.0), tea("설탕", 1.0)),
        listOf(
            step("절이기", "오이는 얇게, 양파가 있으면 채 썰어 소금에 절여요.", "오이", "양파", "소금", minutes = 5),
            step("무치기", "물기를 짜고 고춧가루, 식초, 설탕을 넣어 무쳐요.", "고춧가루", "식초", "설탕"),
        ),
    ),
    Recipe(
        "vegetable-pancake", "자투리 채소전", "어떤 채소든 채 썰어 넣는 냉장고 정리 메뉴", 20,
        listOf(
            need("애호박", 100), need("부침가루", 60, flexible = false), extra("양파", 40), extra("당근", 30),
            extra("감자", 50), extra("버섯", 30), extra("양배추", 40),
        ),
        listOf(water(80), spoon("식용유", 2.0)),
        listOf(
            step("채 썰기", "채소를 모두 가늘게 채 썰어요.", "애호박", "양파", "당근", "감자", "버섯", "양배추"),
            step("반죽하기", "부침가루와 물을 섞고 채소를 넣어요. 채소가 겨우 묻을 정도면 충분해요.", "부침가루", "물"),
            step("앞면 부치기", "식용유를 넉넉히 두르고 얇게 펴서 중불에 부쳐요. 한 장이 크면 여러 장으로 나눠요.", "식용유", minutes = 4),
            step("뒷면 부치기", "뒤집어서 가장자리가 바삭해질 때까지 부쳐요.", minutes = 3),
        ),
    ),
    Recipe(
        "beef-mushroom", "소고기버섯볶음", "금방 상하는 고기와 버섯을 함께", 15,
        listOf(need("소고기", 120), need("버섯", 80), extra("양파", 40), extra("대파", 20)),
        listOf(spoon("간장", 1.0), spoon("설탕", 0.5), spoon("식용유", 0.5)),
        listOf(
            step("채소 썰기", "버섯과 나머지 채소를 먹기 좋게 썰어요.", "버섯", "양파", "대파"),
            step("밑간하기", "소고기를 얇게 썰어 간장과 설탕에 버무려요. $WASH_BOARD", "소고기", "간장", "설탕", minutes = 5),
            step("볶기", "식용유를 두르고 센 불에서 고기를 익힌 뒤 채소를 넣고 볶아요.", "식용유", minutes = 5),
        ),
    ),
    Recipe(
        "french-toast", "프렌치토스트", "마른 식빵과 남은 우유를 살리는 아침", 12,
        listOf(need("식빵", 70), need("달걀", 50), need("우유", 50), extra("치즈", 20)),
        listOf(tea("설탕", 1.0), spoon("식용유", 0.5)),
        listOf(
            step("달걀물 만들기", "달걀과 우유, 설탕을 잘 풀어요.", "달걀", "우유", "설탕"),
            step("적시기", "식빵 앞뒤를 달걀물에 충분히 적셔요.", "식빵", minutes = 1),
            step("굽기", "식용유를 두르고 약불에서 양면을 노릇하게 구워요. 속까지 익혀요.", "식용유", minutes = 5),
            step("담기", "뜨거울 때 치즈를 올려요.", "치즈", onlyWith = listOf("치즈")),
        ),
    ),
    Recipe(
        "egg-drop-soup", "달걀국", "달걀 한두 개와 대파만 있으면 되는 국", 10,
        listOf(need("달걀", 50), extra("대파", 20), extra("양파", 30), extra("두부", 50)),
        listOf(water(350), tea("국간장", 1.0), tea("소금", 0.5)),
        listOf(
            step("준비하기", "달걀은 풀고, 나머지 재료가 있으면 얇게 썰어요.", "달걀", "대파", "양파", "두부"),
            step("국물 끓이기", "물에 국간장을 넣고 끓여요. 양파와 두부가 있으면 이때 넣어요.", "물", "국간장", minutes = 4),
            step("달걀 풀기", "국물이 끓을 때 달걀을 가늘게 둘러 붓고, 젓지 말고 완전히 익혀요.", minutes = 1),
            step("간하기", "소금으로 간하고 대파가 있으면 올려요.", "소금"),
        ),
    ),
    Recipe(
        "kimchi-soup", "김칫국", "조금 남은 김치로 끓이는 개운한 국", 20,
        listOf(need("김치", 100), extra("콩나물", 60), extra("두부", 60), extra("대파", 20)),
        listOf(water(400), tea("국간장", 1.0), tea("다진 마늘", 0.5)),
        listOf(
            step("썰기", "김치와 나머지 재료를 먹기 좋게 썰어요.", "김치", "콩나물", "두부", "대파"),
            step("끓이기", "물에 김치와 국간장을 넣고, 콩나물이 있으면 함께 넣어요. 끓기 시작하면 타이머를 켜요.", "물", "국간장", minutes = 12),
            step("마무리", "다진 마늘을 넣고, 두부와 대파가 있으면 올려 한소끔 더 끓여요.", "다진 마늘", minutes = 2),
        ),
    ),
    Recipe(
        "shredded-potato", "감자채볶음", "감자 한 개로 만드는 빠른 반찬", 15,
        listOf(need("감자", 150), extra("양파", 40), extra("당근", 25), extra("베이컨", 20)),
        listOf(spoon("식용유", 1.0), tea("소금", 0.25)),
        listOf(
            step("채 썰기", "감자는 싹과 초록 부분을 도려내고 가늘게 채 썰어요. 나머지도 비슷하게 썰어요.", "감자", "양파", "당근", "베이컨"),
            step("전분 빼기", "감자를 찬물에 담갔다가 물기를 빼요.", minutes = 3),
            step("볶기", "식용유를 두르고 감자부터 볶다가 나머지를 넣어 익혀요.", "식용유", minutes = 6),
            step("간하기", "소금을 뿌리고 가볍게 섞어요. $TASTE", "소금"),
        ),
    ),
    Recipe(
        "cabbage-stir-fry", "양배추볶음", "반 통 남은 양배추를 줄이는 간단 볶음", 10,
        listOf(need("양배추", 150), extra("베이컨", 30), extra("양파", 40), extra("당근", 20)),
        listOf(spoon("식용유", 0.5), tea("간장", 1.0)),
        listOf(
            step("썰기", "양배추와 나머지 재료를 한입 크기로 썰어요.", "양배추", "베이컨", "양파", "당근"),
            step("볶기", "식용유를 두르고 센 불에서 볶아요. 베이컨이 있으면 먼저 익혀요.", "식용유", minutes = 5),
            step("간하기", "간장을 팬 가장자리에 둘러 향을 내고 섞어요.", "간장"),
        ),
    ),
)
