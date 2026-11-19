package com.example.yaho.entity.review;

import com.example.yaho.entity.UpdatedAt;
import com.example.yaho.entity.user.Users;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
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

    //양방향 관계란

    @OneToMany(mappedBy = "review", fetch = FetchType.EAGER)
    @Builder.Default
    private List<ReviewPhoto> photos = new ArrayList<>();
}
