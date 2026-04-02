package sywooda.baseapiserver.common.db.primary.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Table(
        name = "member_role",
        indexes = {@Index(name = "idx_role_id", columnList = "role_id")}
)
@IdClass(MemberRole.PK.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberRole {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Member member;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Role role;

    @EqualsAndHashCode
    @NoArgsConstructor
    public static class PK implements Serializable {
        private Long member;
        private Long role;
    }
}
