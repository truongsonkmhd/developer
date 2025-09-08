package vn.gov.moit.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.gov.moit.domain.FileStorage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FileStorageRepository extends JpaRepository<FileStorage, UUID> {
    @Query("SELECT COALESCE(SUM(f.fileSize), 0) FROM FileStorage f WHERE f.username = :username")
    Long sumFileSizeByUsername(@Param("username") String username);

    @Query("select f from FileStorage f where f.username = :username and (:name is null or upper(f.name) like :name)")
    Page<FileStorage> pageFileStorage(String username, String name, Pageable pageable);

    @Query("select f from FileStorage f where f.username = ?1")
    List<FileStorage> listFile(String username);

    @Query("select f from FileStorage f where f.idFileServer = ?1")
    Optional<FileStorage> findInFileServer(UUID idFileServer);
}
