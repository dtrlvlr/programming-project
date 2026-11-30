package kr.popollink.backend.matching.history;

import jakarta.persistence.*;
import kr.popollink.backend.member.persistence.MemberEntity;
import java.time.OffsetDateTime;

@Entity
@Table(name = "match_histories")
public class MatchHistoryEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;
    @Column(nullable = false, length = 20) private String type;
    @Column(nullable = false, columnDefinition = "text") private String resultsJson;
    @Column(nullable = false, updatable = false) private OffsetDateTime createdAt;
    protected MatchHistoryEntity() {}
    public MatchHistoryEntity(MemberEntity member, String type, String resultsJson) { this.member=member; this.type=type; this.resultsJson=resultsJson; }
    @PrePersist void onCreate(){if(createdAt==null)createdAt=OffsetDateTime.now();}
    public Long getId(){return id;} public String getType(){return type;} public String getResultsJson(){return resultsJson;} public OffsetDateTime getCreatedAt(){return createdAt;}
}
