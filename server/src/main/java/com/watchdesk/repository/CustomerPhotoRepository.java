package com.watchdesk.repository;

import com.watchdesk.entity.CustomerPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerPhotoRepository extends JpaRepository<CustomerPhoto, Long> {
    List<CustomerPhoto> findByCustomerId(Long customerId);
}
