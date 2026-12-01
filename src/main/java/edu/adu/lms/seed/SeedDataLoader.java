/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional, idempotent Seed v2 JSON loader with runtime date shifting and FK integrity validation.
 */
package edu.adu.lms.seed;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import edu.adu.lms.seed.dto.BookCopySeedDto;
import edu.adu.lms.seed.dto.BookSeedDto;
import edu.adu.lms.seed.dto.FineSeedDto;
import edu.adu.lms.seed.dto.LibrarianSeedDto;
import edu.adu.lms.seed.dto.LoanSeedDto;
import edu.adu.lms.seed.dto.MemberSeedDto;
import edu.adu.lms.seed.dto.ReservationSeedDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Loads the Seed v2 JSON dataset into H2 in foreign-key order on an empty database,
 * shifting all operational dates by {@code today - 2026-10-22}.
 */
@Service
public class SeedDataLoader {

    private static final Logger log = LoggerFactory.getLogger(SeedDataLoader.class);

    private final ObjectMapper objectMapper;
    private final SeedProperties seedProperties;
    private final SeedDateShifter dateShifter;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final LibrarianRepository librarianRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;

    public SeedDataLoader(
            ObjectMapper objectMapper,
            SeedProperties seedProperties,
            SeedDateShifter dateShifter,
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            MemberRepository memberRepository,
            LibrarianRepository librarianRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository
    ) {
        this.objectMapper = objectMapper;
        this.seedProperties = seedProperties;
        this.dateShifter = dateShifter;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.librarianRepository = librarianRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Loads Seed v2 from the configured {@code lms.seed.location} directory if all domain tables are empty.
     *
     * @return {@code true} if seed data was loaded, {@code false} if the database was already populated
     */
    @Transactional
    public boolean loadIfEmpty() {
        return doLoadIfEmpty(Path.of(seedProperties.getLocation()));
    }

    /**
     * Loads Seed v2 from the supplied directory if all domain tables are empty.
     *
     * @param seedDirectory directory containing the seven {@code *.json} seed files
     * @return {@code true} if seed data was loaded, {@code false} if the database was already populated
     */
    @Transactional
    public boolean loadFrom(Path seedDirectory) {
        return doLoadIfEmpty(seedDirectory);
    }

    private boolean doLoadIfEmpty(Path seedDirectory) {
        if (isDatabasePopulated()) {
            log.info("Seed loader skipped: database already contains records.");
            return false;
        }

        long deltaDays = dateShifter.computeDeltaDays();

        Map<String, Book> booksByIsbn = loadBooks(seedDirectory);
        Map<String, BookCopy> copiesByBarcode = loadCopies(seedDirectory, booksByIsbn);
        Map<String, Member> membersById = loadMembers(seedDirectory, deltaDays);
        Map<String, Librarian> librariansByUsername = loadLibrarians(seedDirectory);
        Map<String, Loan> loansById = loadLoans(seedDirectory, membersById, copiesByBarcode, deltaDays);
        int fineCount = loadFines(seedDirectory, loansById, librariansByUsername, deltaDays);
        int reservationCount = loadReservations(seedDirectory, membersById, booksByIsbn, copiesByBarcode, deltaDays);

        log.info("Seed v2 loaded from {} (delta={} days): {} books, {} copies, {} members, {} librarians, {} loans, {} fines, {} reservations.",
                seedDirectory, deltaDays, booksByIsbn.size(), copiesByBarcode.size(),
                membersById.size(), librariansByUsername.size(), loansById.size(), fineCount, reservationCount);
        return true;
    }

    private boolean isDatabasePopulated() {
        return bookRepository.count() > 0
                || bookCopyRepository.count() > 0
                || memberRepository.count() > 0
                || librarianRepository.count() > 0
                || loanRepository.count() > 0
                || fineRepository.count() > 0
                || reservationRepository.count() > 0;
    }

    private Map<String, Book> loadBooks(Path seedDir) {
        List<BookSeedDto> dtos = readSeedList(seedDir, "books-openlibrary.json", new TypeReference<>() {});
        List<Book> entities = dtos.stream()
                .map(dto -> new Book(
                        dto.isbn13(), dto.title(), dto.subtitle(), dto.authors(), dto.publisher(),
                        dto.firstPublishYear(), dto.category(), dto.subjects(), dto.pageCount(),
                        dto.coverId(), dto.coverUrl(), dto.openLibraryWorkKey(), dto.referenceOnly()))
                .toList();
        return saveAndIndex(entities, bookRepository::saveAll, Book::getIsbn13, "Book");
    }

    private Map<String, BookCopy> loadCopies(Path seedDir, Map<String, Book> booksByIsbn) {
        List<BookCopySeedDto> dtos = readSeedList(seedDir, "copies.json", new TypeReference<>() {});
        List<BookCopy> entities = dtos.stream()
                .map(dto -> new BookCopy(
                        dto.barcode(),
                        requireEntity(booksByIsbn, dto.isbn13(), "Book", dto.barcode()),
                        dto.status()))
                .toList();
        return saveAndIndex(entities, bookCopyRepository::saveAll, BookCopy::getBarcode, "BookCopy");
    }

    private Map<String, Member> loadMembers(Path seedDir, long deltaDays) {
        List<MemberSeedDto> dtos = readSeedList(seedDir, "members.json", new TypeReference<>() {});
        List<Member> entities = dtos.stream()
                .map(dto -> new Member(
                        dto.memberId(), dto.firstName(), dto.lastName(), dto.email(),
                        dto.memberType(), dto.status(), dto.department(),
                        dateShifter.shift(dto.registeredOn(), deltaDays)))
                .toList();
        return saveAndIndex(entities, memberRepository::saveAll, Member::getMemberId, "Member");
    }

    private Map<String, Librarian> loadLibrarians(Path seedDir) {
        List<LibrarianSeedDto> dtos = readSeedList(seedDir, "librarians.json", new TypeReference<>() {});
        List<Librarian> entities = dtos.stream()
                .map(dto -> new Librarian(dto.username(), dto.displayName(), dto.email(), dto.role()))
                .toList();
        return saveAndIndex(entities, librarianRepository::saveAll, Librarian::getUsername, "Librarian");
    }

    private Map<String, Loan> loadLoans(
            Path seedDir,
            Map<String, Member> membersById,
            Map<String, BookCopy> copiesByBarcode,
            long deltaDays
    ) {
        List<LoanSeedDto> dtos = readSeedList(seedDir, "loans.json", new TypeReference<>() {});
        List<Loan> entities = dtos.stream()
                .map(dto -> new Loan(
                        dto.loanId(),
                        requireEntity(membersById, dto.memberId(), "Member", dto.loanId()),
                        requireEntity(copiesByBarcode, dto.copyBarcode(), "BookCopy", dto.loanId()),
                        dateShifter.shift(dto.checkoutDate(), deltaDays),
                        dateShifter.shift(dto.dueDate(), deltaDays),
                        dateShifter.shift(dto.returnDate(), deltaDays),
                        dto.status(),
                        dto.renewalCount(),
                        dateShifter.shift(dto.renewedOn(), deltaDays),
                        dateShifter.shift(dto.lostReportedOn(), deltaDays),
                        null))
                .toList();
        return saveAndIndex(entities, loanRepository::saveAll, Loan::getLoanId, "Loan");
    }

    private int loadFines(
            Path seedDir,
            Map<String, Loan> loansById,
            Map<String, Librarian> librariansByUsername,
            long deltaDays
    ) {
        List<FineSeedDto> dtos = readSeedList(seedDir, "fines.json", new TypeReference<>() {});
        List<Fine> entities = dtos.stream()
                .map(dto -> toFineEntity(dto, loansById, librariansByUsername, deltaDays))
                .toList();
        return fineRepository.saveAll(entities).size();
    }

    private Fine toFineEntity(
            FineSeedDto dto,
            Map<String, Loan> loansById,
            Map<String, Librarian> librariansByUsername,
            long deltaDays
    ) {
        Loan loan = requireEntity(loansById, dto.loanId(), "Loan", dto.fineId());
        if (!loan.getMember().getMemberId().equals(dto.memberId())) {
            throw new IllegalStateException(
                    "Fine " + dto.fineId() + " memberId " + dto.memberId()
                            + " does not match loan " + dto.loanId() + " member " + loan.getMember().getMemberId());
        }
        Librarian settledBy = dto.settledBy() == null
                ? null
                : requireEntity(librariansByUsername, dto.settledBy(), "Librarian", dto.fineId());
        return new Fine(
                dto.fineId(), loan, settledBy, dto.overdueDays(), dto.amount(),
                dto.currency(), dto.status(),
                dateShifter.shift(dto.assessedOn(), deltaDays),
                dateShifter.shift(dto.settledOn(), deltaDays));
    }

    private int loadReservations(
            Path seedDir,
            Map<String, Member> membersById,
            Map<String, Book> booksByIsbn,
            Map<String, BookCopy> copiesByBarcode,
            long deltaDays
    ) {
        List<ReservationSeedDto> dtos = readSeedList(seedDir, "reservations.json", new TypeReference<>() {});
        List<Reservation> entities = dtos.stream()
                .map(dto -> new Reservation(
                        dto.reservationId(),
                        requireEntity(membersById, dto.memberId(), "Member", dto.reservationId()),
                        requireEntity(booksByIsbn, dto.isbn13(), "Book", dto.reservationId()),
                        dto.readyCopyBarcode() == null
                                ? null
                                : requireEntity(copiesByBarcode, dto.readyCopyBarcode(), "BookCopy", dto.reservationId()),
                        dto.queuePosition(),
                        dto.status(),
                        dateShifter.shift(dto.createdOn(), deltaDays),
                        dateShifter.shift(dto.readyOn(), deltaDays),
                        dateShifter.shift(dto.holdUntil(), deltaDays)))
                .toList();
        return reservationRepository.saveAll(entities).size();
    }

    private <T> List<T> readSeedList(Path seedDir, String fileName, TypeReference<List<T>> typeRef) {
        Path file = seedDir.resolve(fileName);
        if (!Files.isRegularFile(file)) {
            throw new IllegalStateException("Seed file not found: " + file.toAbsolutePath());
        }
        try {
            return objectMapper.readValue(file.toFile(), typeRef);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read seed file: " + file.toAbsolutePath(), ex);
        }
    }

    private static <E> Map<String, E> saveAndIndex(
            List<E> entities,
            UnaryOperator<List<E>> saver,
            Function<E, String> keyExtractor,
            String entityLabel
    ) {
        List<E> saved = saver.apply(entities);
        Map<String, E> index = new LinkedHashMap<>(saved.size());
        for (E entity : saved) {
            String key = keyExtractor.apply(entity);
            if (index.put(key, entity) != null) {
                throw new IllegalStateException("Duplicate " + entityLabel + " natural key in seed data: " + key);
            }
        }
        return index;
    }

    private static <E> E requireEntity(Map<String, E> index, String key, String targetType, String ownerId) {
        E entity = index.get(key);
        if (entity == null) {
            throw new IllegalStateException(
                    "Missing " + targetType + " reference '" + key + "' while loading " + ownerId);
        }
        return entity;
    }
}
