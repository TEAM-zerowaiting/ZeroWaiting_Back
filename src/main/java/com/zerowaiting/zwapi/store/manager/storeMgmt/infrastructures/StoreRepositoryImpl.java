package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import static com.zerowaiting.zwapi.store.manager.storeMgmt.domain.QStore.store;
import static com.zerowaiting.zwapi.store.shared.menu.domain.QMenu.menu;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class StoreRepositoryImpl implements StoreRepositoryCustom {
    private final JPAQueryFactory queryFactory;
    private final int PAGE_SIZE = 10;   //한 번에 가져올 데이터 양

    @Override
    public List<Store> findStoresByDynamicQuery(RequirementsRequest request, Long prev) {
        long offset = (prev != null) ? prev: 0L;

        return queryFactory
                .selectFrom(store)
                .distinct()
                .leftJoin(store.menus, menu)
                .where(
                        eqCategory(request.getCategory()),
                        eqRegion(request.getRegion()),
                        eqClassification(request.getClassification()),
                        betweenPrice(request.getMinPrice(), request.getMaxPrice()),
                        containsKeyword(request.getKeyword()),
                        isEvent(request.getEvent())
                )
                .offset(offset)     //시작 지점 설정
                .limit(PAGE_SIZE)   //10개로 제한
                //.where(store.isActive.isTrue())
                .fetch();
    }

    @Override
    public List<Store> findNearbyStores(List<Long> storeIds) {
        if(storeIds == null || storeIds.isEmpty()) {
            return List.of();   //주변에 가게가 없으면 빈 리스트 반환
        }

        return queryFactory
                .selectFrom(store)
                .where(
                        store.id.in(storeIds),    // 🌟 MongoDB에서 찾은 ID들만 조회
                        store.isActive.isTrue()
                )
                .fetch();
    }

    //각 필드별 조건을 만드는 boolean 메서드
    private BooleanExpression eqCategory(String category) {
        // StringUtils.hasText()는 null, 빈 문자열(""), 공백(" ")을 모두 걸러줍니다.
        return StringUtils.hasText(category) ? store.category.eq(category) : null;
    }

    private BooleanExpression eqRegion(String region) {
        // Store 엔티티의 필드명에 따라 store.region 또는 store.address 로 맞춰주세요
        return StringUtils.hasText(region) ? store.address.eq(region) : null;
    }

    //store에서 menu
    private BooleanExpression eqClassification(String classification) {
        return StringUtils.hasText(classification) ? menu.classification.eq(classification) : null;
    }

    private BooleanExpression containsKeyword(String keyword) {
        // 가게 이름이나 소개글 등에 키워드가 '포함(LIKE %keyword%)'되어 있는지 검사
        return StringUtils.hasText(keyword) ? store.name.contains(keyword).or(store.intro.contains(keyword)) : null;
    }

    //store에서 menu
    private BooleanExpression isEvent(Boolean event) {
        if (event == null) {
            return null; // 프론트에서 event 값을 안 보냈을 때 (전체 조회)
        }
        if (event) {
            // true: 이벤트 중인 메뉴가 있는 가게
            return menu.discountPercent.gt(0).or(menu.timeAttack.isTrue());
        } else {
            // false: 이벤트 안 하는 메뉴
            return menu.discountPercent.eq(0).and(menu.timeAttack.isFalse());
        }
    }

    //store에서 menu
    private BooleanExpression betweenPrice(Integer minPrice, Integer maxPrice) {
        //menu 테이블이 price와 비교
        if (minPrice != null && maxPrice != null) {
            return menu.price.between(minPrice, maxPrice); // price 필드가 있다고 가정
        } else if (minPrice != null) {
            return menu.price.goe(minPrice); // >= minPrice
        } else if (maxPrice != null) {
            return menu.price.loe(maxPrice); // <= maxPrice
        }
        return null;
    }
}
