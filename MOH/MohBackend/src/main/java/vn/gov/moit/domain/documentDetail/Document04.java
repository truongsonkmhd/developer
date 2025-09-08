package vn.gov.moit.domain.documentDetail;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "document_04")
public class Document04 extends AbstractDocumentDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id", nullable = false)
    private Long id;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Document04 that = (Document04) o;
        return (
            Objects.equals(getId(), that.getId()) &&
            Objects.equals(getDocument(), that.getDocument())
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getDocument());
    }
}
