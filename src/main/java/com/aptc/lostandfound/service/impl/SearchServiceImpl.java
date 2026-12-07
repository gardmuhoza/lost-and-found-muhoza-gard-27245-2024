/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service.impl;

import com.aptc.lostandfound.entity.FoundItem;
import com.aptc.lostandfound.entity.LostItem;
import com.aptc.lostandfound.repository.FoundItemRepository;
import com.aptc.lostandfound.repository.LostItemRepository;
import com.aptc.lostandfound.service.SearchService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private LostItemRepository lostItemRepository;

    @Autowired
    private FoundItemRepository foundItemRepository;

    @Override
    public List<LostItem> searchLostItems(String keyword, String category, String location, String status) {
        Specification<LostItem> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isEmpty()) {
                String likePattern = "%" + keyword.toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), likePattern);
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), likePattern);
                predicates.add(criteriaBuilder.or(titleMatch, descMatch));
            }
            if (category != null && !category.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("category"), category));
            }
            if (location != null && !location.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("location")), "%" + location.toLowerCase() + "%"));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return lostItemRepository.findAll(spec);
    }

    @Override
    public List<FoundItem> searchFoundItems(String keyword, String category, String location, String status) {
        Specification<FoundItem> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isEmpty()) {
                String likePattern = "%" + keyword.toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), likePattern);
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), likePattern);
                predicates.add(criteriaBuilder.or(titleMatch, descMatch));
            }
            if (category != null && !category.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("category"), category));
            }
            if (location != null && !location.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("location")), "%" + location.toLowerCase() + "%"));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return foundItemRepository.findAll(spec);
    }

    @Override
    public List<?> searchItems(String type, String keyword, String location, LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("start_date must be before or equal to end_date");
        }
        if ("lost".equalsIgnoreCase(type)) {
            Specification<LostItem> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
                addCommonSearchPredicates(root, cb, predicates, keyword, location);
                if (startDate != null) predicates.add(cb.greaterThanOrEqualTo(root.get("lostDate"), startDate));
                if (endDate != null) predicates.add(cb.lessThanOrEqualTo(root.get("lostDate"), endDate));
                return cb.and(predicates.toArray(new Predicate[0]));
            };
            return lostItemRepository.findAll(spec);
        }
        if ("found".equalsIgnoreCase(type)) {
            Specification<FoundItem> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
                addCommonSearchPredicates(root, cb, predicates, keyword, location);
                if (startDate != null) predicates.add(cb.greaterThanOrEqualTo(root.get("foundDate"), startDate));
                if (endDate != null) predicates.add(cb.lessThanOrEqualTo(root.get("foundDate"), endDate));
                return cb.and(predicates.toArray(new Predicate[0]));
            };
            return foundItemRepository.findAll(spec);
        }
        throw new IllegalArgumentException("type must be lost or found");
    }

    private void addCommonSearchPredicates(jakarta.persistence.criteria.Root<?> root,
                                           jakarta.persistence.criteria.CriteriaBuilder cb,
                                           List<Predicate> predicates, String keyword, String location) {
        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.toLowerCase() + "%";
            predicates.add(cb.or(cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)));
        }
        if (location != null && !location.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("location")), "%" + location.toLowerCase() + "%"));
        }
    }
}
