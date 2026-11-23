package com.zerowaiting.zwapi.store.user.search;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.zerowaiting.zwapi.global.scheduler.timeslot.QTableTimeSlot;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.*;
import com.zerowaiting.zwapi.store.shared.menu.domain.QMenu;
import com.zerowaiting.zwapi.store.shared.table.domain.QStoreTable;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class StoreRepositoryImpl implements SearchStoreRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Store> findStoresByDynamicQuery(RequirementsRequest request, List<Long> nearbyStoreIds) {
        QStore store = QStore.store;
        QMenu menu = QMenu.menu;
        QStoreAmenity amenity = QStoreAmenity.storeAmenity;
        QStoreDiscountEvent discountEvent = QStoreDiscountEvent.storeDiscountEvent;
        QStorePaymentMethod paymentMethod = QStorePaymentMethod.storePaymentMethod;
        QStoreTable storeTable = QStoreTable.storeTable;
        QTableTimeSlot timeSlot = QTableTimeSlot.tableTimeSlot;

        BooleanBuilder builder = new BooleanBuilder();

        // 기본: 활성화된 가게만
        builder.and(store.isActive.isTrue());

        // nearby: MongoDB에서 뽑은 ID 목록으로 필터
        if (nearbyStoreIds != null && !nearbyStoreIds.isEmpty()) {
            builder.and(store.id.in(nearbyStoreIds));
        }

        // mainCategory
        if (request.getMainCategory() != null) {
            builder.and(store.mainCategory.eq(request.getMainCategory()));
        }

        // event: StoreDiscountEvent가 존재하는 가게
        if (Boolean.TRUE.equals(request.getEvent())) {
            builder.and(store.id.in(
                    JPAExpressions.select(discountEvent.store.id)
                            .from(discountEvent)
            ));
        }

        // minPrice / maxPrice: 해당 가게 메뉴 중 범위 안에 드는 게 하나라도 있으면
        if (request.getMinPrice() != null || request.getMaxPrice() != null) {
            var priceSubQuery = JPAExpressions.select(menu.store.id).from(menu);
            if (request.getMinPrice() != null) {
                priceSubQuery.where(menu.price.goe(request.getMinPrice()));
            }
            if (request.getMaxPrice() != null) {
                priceSubQuery.where(menu.price.loe(request.getMaxPrice()));
            }
            builder.and(store.id.in(priceSubQuery));
        }

        // headCount + date + time: 해당 날짜/시간에 수용 가능한 예약 가능 테이블이 있는 가게
        if (request.getHeadCount() != null
                && request.getDate() != null
                && request.getTime() != null) {

            LocalDateTime requestDateTime = LocalDateTime.of(request.getDate(), request.getTime());

            builder.and(store.id.in(
                    JPAExpressions.select(storeTable.store.id)
                            .from(storeTable)
                            .join(timeSlot).on(timeSlot.id.storeTableId.eq(storeTable.id))
                            .where(
                                    storeTable.tableCapacity.goe(request.getHeadCount()),
                                    storeTable.isActive.isTrue(),
                                    timeSlot.id.dateTime.eq(requestDateTime),
                                    timeSlot.isActive.eq(0L)
                            )
            ));
        }

        // searchWord: store 필드들 + 연관 엔티티 필드들에 포함되면 ok
        if (request.getSearchWord() != null && !request.getSearchWord().isBlank()) {
            String keyword = "%" + request.getSearchWord() + "%";

            BooleanBuilder searchBuilder = new BooleanBuilder();

            // Store 자체 필드
            searchBuilder.or(store.name.like(keyword));
            searchBuilder.or(store.intro.like(keyword));
            searchBuilder.or(store.explanation.like(keyword));
            searchBuilder.or(store.note.like(keyword));
            searchBuilder.or(store.discountEvent.like(keyword));

            // StoreAmenity
            searchBuilder.or(store.id.in(
                    JPAExpressions.select(amenity.store.id)
                            .from(amenity)
                            .where(amenity.amenity.like(keyword))
            ));

            // StoreDiscountEvent
            searchBuilder.or(store.id.in(
                    JPAExpressions.select(discountEvent.store.id)
                            .from(discountEvent)
                            .where(discountEvent.title.like(keyword)
                                    .or(discountEvent.text.like(keyword)))
            ));

            // StorePaymentMethod
            searchBuilder.or(store.id.in(
                    JPAExpressions.select(paymentMethod.store.id)
                            .from(paymentMethod)
                            .where(paymentMethod.paymentMethod.like(keyword))
            ));

            // Menu
            searchBuilder.or(store.id.in(
                    JPAExpressions.select(menu.store.id)
                            .from(menu)
                            .where(menu.name.like(keyword))
            ));

            builder.and(searchBuilder);
        }

        return queryFactory
                .selectFrom(store)
                .leftJoin(store.thumbnails).fetchJoin()
                .where(builder)
                .distinct()
                .fetch();
    }
}