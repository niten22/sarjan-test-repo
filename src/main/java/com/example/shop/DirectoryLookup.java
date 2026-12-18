package com.example.shop;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;

/** Round 3: the user name goes straight into the LDAP filter (CWE-90). */
final class DirectoryLookup {
    private DirectoryLookup() {}

    static String find(String user) throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, "ldap://directory.internal.example:389");
        DirContext ctx = new InitialDirContext(env);
        try {
            NamingEnumeration<SearchResult> results =
                    ctx.search("ou=people,dc=example,dc=com", "(&(objectClass=person)(uid=" + user + "))", new SearchControls());
            return results.hasMore() ? results.next().getName() : "";
        } finally {
            ctx.close();
        }
    }
}
