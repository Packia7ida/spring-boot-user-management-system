package org.example.model;

import jakarta.persistence.criteria.*;
        import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class BuildMultipleSpecification<T> implements Specification<T> {

    private static final Logger log = LoggerFactory.getLogger(BuildMultipleSpecification.class);

    private List<ColumnDefinition> list = new ArrayList<>();
    private String condition;

    public void add(ColumnDefinition columnDefinition) {
        list.add(columnDefinition);
    }

    public void assign(String condition) {
        this.condition = condition;
    }

    private List<Specification<T>> specifications = new ArrayList<>();

    @Override
    public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
        List<Predicate> predicates = new ArrayList<>();

        // Iterate through ColumnDefinition objects
        for (ColumnDefinition column : list) {
            if (column.getSearchText() != null && !column.getSearchText().isEmpty()) {
                if (column.getSearchText().size() == 1) {
                    predicates.add(criteriaBuilder.equal(
                            root.get(column.getFieldName()),
                            column.getSearchText().get(0)
                    ));
                } else {
                    predicates.add(root.get(column.getFieldName()).in(column.getSearchText()));
                }
            }

            if (column.getSearchValue() != null && !column.getSearchValue().isEmpty()) {
                Expression<Integer> expression = root.get(column.getFieldName());
                predicates.add(expression.in(column.getSearchValue()));
            }

            if (column.getDateFrom() != null && column.getDateTill() != null) {
                predicates.add(criteriaBuilder.between(
                        root.get(column.getFieldName()),
                        column.getDateFrom(),
                        column.getDateTill()
                ));
            } else if (column.getDateFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get(column.getFieldName()), column.getDateFrom()
                ));
            } else if (column.getDateTill() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get(column.getFieldName()), column.getDateTill()
                ));
            }

            if (column.getSearchDecimal() != null && !column.getSearchDecimal().isEmpty()) {
                if (column.getSearchDecimal().size() == 1) {
                    predicates.add(criteriaBuilder.equal(
                            root.get(column.getFieldName()), column.getSearchDecimal().get(0)
                    ));
                } else {
                    predicates.add(root.get(column.getFieldName()).in(column.getSearchDecimal()));
                }
            }

            if (column.getRangeFrom() != null && column.getRangeTo() != null) {
                predicates.add(criteriaBuilder.between(
                        root.get(column.getFieldName()), column.getRangeFrom(), column.getRangeTo()
                ));
            }

            if (column.getSearch() != null) {
                Expression<Long> expression = root.get(column.getFieldName());
                predicates.add(criteriaBuilder.equal(expression, column.getSearch()));
            }

            if (column.getAppStatus() != null) {
                Expression<String> expression = root.get(column.getFieldName());
                predicates.add(criteriaBuilder.equal(expression, column.getAppStatus()));
            }

            if (column.getSubFieldName() != null) {
                Path<Object> subField = root.get(column.getFieldName()).get(column.getSubFieldName());
                predicates.add(criteriaBuilder.isNotNull(subField));
            }

            if (specifications != null) {
                for (Specification<T> specification : specifications) {
                    predicates.add(specification.toPredicate(root, query, criteriaBuilder));
                }
            }
        }

        return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    }

    public List<Predicate> addPredicates(String condition, Expression<?> expression, ColumnDefinition column, List<Predicate> predicates) {
        if (expression.getJavaType().isEnum()) {
            predicates.add(expression.in(column.getSearchText()));
        } else if (column.getSearchText() != null) {
            predicates.add(expression.in(column.getSearchText()));
        }
        return predicates;
    }
}


