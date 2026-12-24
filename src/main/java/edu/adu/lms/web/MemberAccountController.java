/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Member self-service portal controller resolving account strictly from authenticated principal (LMS-013, BR-001, BR-011).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.MemberAccountService;
import edu.adu.lms.circulation.MemberAccountView;
import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberAccountController {

    private final MemberAccountService memberAccountService;

    public MemberAccountController(MemberAccountService memberAccountService) {
        this.memberAccountService = memberAccountService;
    }

    @GetMapping("/me/account")
    public String memberAccount(@AuthenticationPrincipal LmsUserPrincipal principal, Model model) {
        MemberAccountView account = memberAccountService.loadByMemberId(principal.getPrincipalKey());
        model.addAttribute("principal", principal);
        model.addAttribute("account", account);
        model.addAttribute("memberStatus", account.status());
        model.addAttribute("memberSuspended", account.suspended());
        model.addAttribute("activeNav", "account");
        return "member/account";
    }
}
