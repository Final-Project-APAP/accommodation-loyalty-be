package apap.ti._5.accomodation_2306222771_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import java.util.List;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "room")
@SQLDelete(sql = "UPDATE room SET deleted_at = NOW() WHERE room_id = ?")
@Where(clause = "deleted_at IS NULL")
public class Room {
    @Id
    @Column(name = "room_id", nullable = false)
    private String roomId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "availability_status", nullable = false)
    private int availabilityStatus;

    @Column(name = "active_room", nullable = false)
    private int activeRoom;

    @Column(name = "maintenance_start", nullable = false, updatable = false)
    private LocalDateTime maintenanceStart;

    @Column(name = "maintenance_end", nullable = false)
    private LocalDateTime maintenanceEnd;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_type_id", referencedColumnName = "room_type_id")
    private RoomType roomType;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Where(clause = "deleted_at IS NULL")
    private List<AccommodationBooking> listAccommodationBooking;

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
