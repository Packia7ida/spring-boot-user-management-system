package org.example.utils;

import org.example.model.ColumnDefinition;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Utils {
    public Sort getJpaSort(List<ColumnDefinition> columnDefinitions) {
        List<Sort.Order> orders = new ArrayList<>();

        for (ColumnDefinition column : columnDefinitions) {
            if (column.getSortAsc() != null) {
                Sort.Order order = column.getSortAsc() ?
                        Sort.Order.asc(column.getFieldName()) : Sort.Order.desc(column.getFieldName());
                orders.add(order);
            }
        }

        return Sort.by(orders);  // Sort by all provided orders
    }
}
