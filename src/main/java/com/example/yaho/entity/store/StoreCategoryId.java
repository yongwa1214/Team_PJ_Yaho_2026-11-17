package com.example.yaho.entity.store;


import com.example.yaho.configuration.enumCode.model.store.EnumStoreCategory;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class StoreCategoryId implements Serializable {

    private Long storeId;

    private EnumStoreCategory category;
}
