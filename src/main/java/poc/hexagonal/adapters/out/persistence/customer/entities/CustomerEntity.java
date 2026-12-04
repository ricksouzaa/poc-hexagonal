package poc.hexagonal.adapters.out.persistence.customer.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "customer")
@DynamicInsert
@DynamicUpdate
public class CustomerEntity {

  /** Atribuído pelo domínio (gerado no build() do Customer), não pelo banco. */
  @Id
  private String            id;
  private String            name;
  private LocalDate         birthday;
  @Column(name = "tax_id_number", length = 11)
  private String            taxIdNumber;
  @Embedded
  private AddressEmbeddable address;

}
