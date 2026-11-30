package kr.popollink.backend.favorite;

import jakarta.persistence.*;
import kr.popollink.backend.animal.persistence.RescueAnimalEntity;
import kr.popollink.backend.member.persistence.MemberEntity;

@Entity
@Table(name = "favorite_animals", uniqueConstraints = @UniqueConstraint(columnNames = {"member_id", "animal_id"}))
public class FavoriteAnimalEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "animal_id", nullable = false)
    private RescueAnimalEntity animal;
    protected FavoriteAnimalEntity() {}
    public FavoriteAnimalEntity(MemberEntity member, RescueAnimalEntity animal) { this.member = member; this.animal = animal; }
    public Long getId() { return id; }
    public RescueAnimalEntity getAnimal() { return animal; }
}
