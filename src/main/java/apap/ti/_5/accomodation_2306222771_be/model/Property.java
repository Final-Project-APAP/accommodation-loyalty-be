package apap.ti._5.accomodation_2306222771_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "property")
@SQLDelete(sql = "UPDATE property SET deleted_at = NOW() WHERE property_id = ?")
@Where(clause = "deleted_at IS NULL")
public class Property {

    @Id
    @Column(name = "property_id", nullable = false)
    private String propertyId;

    @Column(name = "property_name", nullable = false)
    private String propertyName;

    @Column(name = "type", nullable = false)
    private int type;

    @Column(name = "address", nullable = false)
    private String address;

    @Column(name = "province", nullable = false)
    private int province;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "total_room", nullable = false)
    private int totalRoom;

    @Column(name = "active_status", nullable = false)
    private int activeStatus;

    @Column(name = "income", nullable = false)
    private int income;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Where(clause = "deleted_at IS NULL")
    private List<RoomType> listRoomType;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "updated_date", nullable = false)
    private LocalDateTime updatedDate;

    @Column(name = "deleted_at", nullable = true)
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = LocalDateTime.now();
    }
}
