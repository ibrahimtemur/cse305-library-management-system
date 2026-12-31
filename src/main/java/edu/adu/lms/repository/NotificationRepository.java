/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for in-app Notification entities (LMS-017).
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
            SELECT n
            FROM Notification n
            LEFT JOIN FETCH n.reservation
            WHERE n.member.memberId = :memberId
            ORDER BY n.createdOn DESC, n.id DESC
            """)
    List<Notification> findByMemberIdWithDetails(@Param("memberId") String memberId);

    long countByMemberMemberIdAndReadOnIsNull(String memberId);

    Optional<Notification> findByNotificationIdAndMemberMemberId(String notificationId, String memberId);

    @Query("SELECT n.notificationId FROM Notification n")
    List<String> findAllNotificationIds();
}
