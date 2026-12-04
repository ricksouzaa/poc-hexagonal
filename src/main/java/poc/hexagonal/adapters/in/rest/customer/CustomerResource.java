package poc.hexagonal.adapters.in.rest.customer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.CustomerRequest;
import poc.hexagonal.adapters.in.rest.customer.dtos.response.CustomerResponse;
import poc.hexagonal.adapters.in.rest.customer.mappers.CustomerResourceMapper;
import poc.hexagonal.application.core.customer.application.ports.in.CustomerServicePort;
import poc.hexagonal.application.core.customer.domain.CustomerId;

import java.util.List;

import static org.springframework.http.ResponseEntity.created;
import static org.springframework.http.ResponseEntity.noContent;
import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;

/**
 * Adapter de entrada REST. Só traduz HTTP para chamadas da porta e de volta.
 * Erros do núcleo são convertidos em status HTTP no {@code RestExceptionHandler}.
 */
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
class CustomerResource {

  private final CustomerServicePort    customerServicePort;
  private final CustomerResourceMapper customerResourceMapper;

  @PostMapping
  ResponseEntity<Void> create(@RequestBody @Valid CustomerRequest customerRequest) {
    var customer = customerResourceMapper.toModel(customerRequest);
    customerServicePort.register(customer);
    var location = fromCurrentRequest().path("/{id}").buildAndExpand(customer.getId().value()).toUri();
    return created(location).build();
  }

  @PutMapping("/{id}")
  ResponseEntity<Void> update(@PathVariable String id, @RequestBody @Valid CustomerRequest customerRequest) {
    customerServicePort.update(new CustomerId(id), customerResourceMapper.toModel(customerRequest));
    return noContent().build();
  }

  @DeleteMapping("/{id}")
  ResponseEntity<Void> deleteById(@PathVariable String id) {
    customerServicePort.delete(new CustomerId(id));
    return noContent().build();
  }

  @GetMapping("/{id}")
  ResponseEntity<CustomerResponse> findById(@PathVariable String id) {
    var customer = customerServicePort.findById(new CustomerId(id));
    return ResponseEntity.ok(customerResourceMapper.toDto(customer));
  }

  @GetMapping
  ResponseEntity<List<CustomerResponse>> listAll() {
    var response = customerServicePort.findAll()
                                      .stream()
                                      .map(customerResourceMapper::toDto)
                                      .toList();
    return CollectionUtils.isEmpty(response) ?
           noContent().build() : ResponseEntity.ok(response);
  }
}
