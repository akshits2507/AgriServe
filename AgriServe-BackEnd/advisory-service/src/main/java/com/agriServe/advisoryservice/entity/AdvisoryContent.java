package com.agriServe.advisoryservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "advisory_content")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdvisoryContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "content_id")
    private Long contentId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Binary file data stored directly in the database. */
    @Lob
    @Column(name = "file_data", columnDefinition = "LONGBLOB")
    private byte[] fileData;

    /** Original filename (e.g. guide.pdf). */
    @Column(name = "file_name", length = 255)
    private String fileName;

    /** MIME type of the file (e.g. application/pdf). */
    @Column(name = "file_content_type", length = 100)
    private String fileContentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    /**
     * UserID of the Extension Officer who uploaded this content.
     */
    @Column(name = "uploaded_by", nullable = false)
    private Long uploadedBy;

    @CreationTimestamp
    @Column(name = "uploaded_date", updatable = false)
    private LocalDateTime uploadedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ContentStatus status = ContentStatus.ACTIVE;
}
