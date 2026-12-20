/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Role landing routes with live member status lookup for BR-011 account viewing (LMS-003, LMS-006).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RoleLandingController {

    private final MemberRepository memberRepository;

    public RoleLandingController(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @GetMapping("/admin/dashboard")
    public String librarianDashboard(@AuthenticationPrincipal LmsUserPrincipal principal, Model model) {
        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "dashboard");
        return "admin/dashboard-placeholder";
    }

    @GetMapping("/me/account")
    public String memberAccount(@AuthenticationPrincipal LmsUserPrincipal principal, Model model) {
        MemberStatus liveStatus = memberRepository.findByMemberIdIgnoreCase(principal.getPrincipalKey())
                .map(Member::getStatus)
                .orElse(principal.getMemberStatus());
        model.addAttribute("principal", principal);
        model.addAttribute("memberStatus", liveStatus);
        model.addAttribute("memberSuspended", liveStatus == MemberStatus.SUSPENDED);
        model.addAttribute("activeNav", "account");
        return "member/account-placeholder";
    }
}
