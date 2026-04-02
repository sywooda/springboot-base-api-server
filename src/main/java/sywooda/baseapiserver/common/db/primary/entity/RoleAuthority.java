package sywooda.baseapiserver.common.db.primary.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Table(
        name = "role_authority",
        indexes = {@Index(name = "idx_authority_id", columnList = "authority_id")}
)
@IdClass(RoleAuthority.PK.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoleAuthority {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Role role;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authority_id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Authority authority;

    @EqualsAndHashCode
    @NoArgsConstructor
    public static class PK implements Serializable {
        private Long role;
        private Long authority;
    }
}
