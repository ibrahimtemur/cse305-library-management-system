/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service stub for desk checkout eligibility and transactional loan creation (LMS-007 TDD Red).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.MemberCirculationGuard;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class CheckoutService {

    public CheckoutService(
            MemberRepository memberRepository,
            BookCopyRepository bookCopyRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            MemberCirculationGuard memberCirculationGuard,
            CopyLifecycleService copyLifecycleService,
            Clock clock
    ) {
    }

    public EligibilityReport evaluate(String rawMemberId, String rawBarcode) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public CheckoutResult checkout(String rawMemberId, String rawBarcode) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
