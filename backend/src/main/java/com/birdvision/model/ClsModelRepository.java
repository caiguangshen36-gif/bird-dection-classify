package com.birdvision.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClsModelRepository extends JpaRepository<ClsModel, Long> {

    Optional<ClsModel> findByModelKey(String modelKey);

    Optional<ClsModel> findByActiveTrue();

    List<ClsModel> findAllByOrderByIdAsc();

    /** 先把所有模型置为非激活（原子、两条 UPDATE 配合唯一约束避免瞬态双激活）。 */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ClsModel m set m.active = false")
    void deactivateAll();

    /** 再激活指定模型。与 {@link #deactivateAll()} 在同一事务内按序执行。 */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ClsModel m set m.active = true where m.modelKey = :key")
    void activateOne(@Param("key") String key);
}
