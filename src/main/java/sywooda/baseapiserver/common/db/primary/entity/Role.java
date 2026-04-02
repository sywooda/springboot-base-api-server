package sywooda.baseapiserver.common.db.primary.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import sywooda.baseapiserver.common.db.base.entity.BaseTimeEntity;

@Entity
@Table(
        name = "role",
        indexes = {@Index(name = "idx_parent_id", columnList = "parent_id")}
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Role extends BaseTimeEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50, nullable = false, unique = true)
    private String name;

    @Column(length = 255)
    private String description;

    // 🌟 논리적 연관관계 (계층형 Role 구조를 위해 자기 참조)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Role parent;
}
