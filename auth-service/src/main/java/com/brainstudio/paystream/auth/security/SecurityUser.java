package com.brainstudio.paystream.auth.security;

import com.brainstudio.paystream.auth.model.Users;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class SecurityUser implements UserDetails {

    private final Users users;

    public SecurityUser(Users users){
        this.users = users;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + users.getRole().name()));
        /*the ROLE_ prefix, the gotcha I flagged.
        Your Role enum has ADMIN, but here it becomes "ROLE_ADMIN".
        Why: Spring's hasRole("ADMIN") check automatically prepends ROLE_ before comparing.
        So if you stored the authority as just "ADMIN", hasRole("ADMIN") would look for "ROLE_ADMIN",
        not find it, and silently deny access.
        The prefix here makes them match. (There's a parallel method hasAuthority("ADMIN") that does no prepending
        — that's the escape hatch when you don't want the convention.
        But for role-based checks, prefix with ROLE_.)
        This mismatch is one of the most common "my roles don't work and I can't tell why" bugs in Spring Security — you now know exactly where it lives. */
    }

    @Override
    public @Nullable String getPassword() {
        /*getPassword() returns the hash.
        This surprises people — the method is named "password" but returns the stored hash.
        That's correct: Spring Security compares the incoming plaintext (which it hashes with the same encoder)
        against this stored hash. It never sees or stores plaintext.
        The name is legacy; the contract is "return whatever you stored to verify against."*/
        return users.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return users.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    /*The three isXxxNonExpired/NonLocked methods returning true —
    these are account-lifecycle flags (is the account expired? locked? password expired?).
    Returning true means "none of these restrictions apply."
    Your schema doesn't track expiry/locking, so they're always fine.
    If you later added a locked column, isAccountNonLocked() would return !user.getLocked().
    For now, hardcoded true is correct and honest*/

    @Override
    public boolean isEnabled() {
        /*isEnabled() maps to your enabled column —
        this is the one lifecycle flag you do track, so it's wired to real data.
        A disabled user (enabled=false) will be rejected by Spring Security even with a correct password.
        That's why you added the column.*/
        return users.getEnabled();
    }
}
