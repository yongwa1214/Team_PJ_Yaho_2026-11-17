
package com.example.yaho.entity.review;

import com.example.yaho.entity.UpdatedAt;
import com.example.yaho.entity.user.Users;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_review_order_id",
        columnNames = "order_id"))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Review extends UpdatedAt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    // 주문 엔티티 연관관계
    private Long orderId;

    @Column(columnDefinition = "TEXT")
    private String userComment;

    @Column(columnDefinition = "TEXT")
    private String ownerComment;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false)
    private boolean isHide = false;

    @OneToMany(mappedBy = "review", fetch = FetchType.EAGER)
    @Builder.Default
    private List<ReviewPhoto> photos = new ArrayList<>();
}
