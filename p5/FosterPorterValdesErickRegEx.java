package p5;
import java.util.regex.*;
import java.io.*;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.ArrayList;

/**
 * Example Java code to use regular expression
 * @author Xunhua Wang (wangxx@jmu.edu). All rights reserved.
 * @date 11/24/2019; further revised on 12/01/2019, 12/04/2019, 12/06/2022
 */
public class FosterPorterValdesErickRegEx {

    //Stores unique emails to count how many times they appear.
    HashMap<String, Integer> uniqueEmails = new HashMap<String, Integer>();

    //
    // 1. The local-part of an email address must not exceed 64 characters
    // 2. The domain part of an email address must not exceed 255 characters
    // 3. The total length of an email address must not exceed 254 characters
    //
    public boolean isLengthValid (String inEmailAddress) {
        boolean result = true;

        int pos = inEmailAddress.indexOf('@');
        if (pos < 0) return false;

        String localuserName = inEmailAddress.substring (0, pos);
        String domainPart = inEmailAddress.substring (pos+1);
        int len1 = localuserName.length();
        int len2 = domainPart.length();
        if (len1 > 64) return false;
        if (len2 > 255) return false;
        if (len1 + len2 > 254) return false;
        return true;
    }

    public void testIsLengthValid () {
        String emailAddress1 = "wangxx@jmu.edu";
        boolean result1 = isLengthValid (emailAddress1);

        String emailAddress2 = "786762D781A7FF4FAC9060892B4044880360B6E00F@CLNTINET08";
        boolean result2 = isLengthValid (emailAddress2);
        System.out.println ("Is " + emailAddress1 + " valid? " + result1);
        System.out.println ("Is " + emailAddress2 + " valid? " + result2);
    }

    public int search (String inPatternString, String inText) {
        Pattern r = Pattern.compile (inPatternString, Pattern.CASE_INSENSITIVE);
        Matcher m = r.matcher (inText);
        int totalCount = 0;

        // System.out.println (System.getProperty("line.separator") + "PATTERN is " + inPatternString + "\tTEXT is " + inText);
        while (m.find()) { // while
            int startIndex = m.start();
            int endIndex = m.end();

            //System.out.println ("Pattern is found: start = " + startIndex + ", end = " + endIndex);
            String str0 = m.group (0);
            str0 = str0.substring (0, str0.length() - 1);
            //System.out.println ("Group 0 = " + str0);

            //
            // Check https://docs.oracle.com/javase/tutorial/essential/regex/groups.html
            // https://docs.oracle.com/javase/7/docs/api/java/util/regex/Matcher.html
            //
            // String str1 = m.group (1);
            // System.out.println ("Group 1 = " + str1);
            //

            if (isLengthValid (str0)) {
                totalCount++;

                if(uniqueEmails.containsKey (str0)){
                    uniqueEmails.put(str0, uniqueEmails.get (str0) + 1);
                }
                else{
                    uniqueEmails.put (str0, 1);
                }
            }
        }

        // System.out.println ("Total matched = " + totalCount);
        return totalCount;
    }

    public String loadFile (String inFilename) throws Exception {
        StringBuffer sb = new StringBuffer (); // hillary-clinton-emails-august-31-release_djvu_copy.txt

        File file = new File(inFilename);
        BufferedReader br = new BufferedReader(new FileReader(file));

        String st;
        while ((st = br.readLine()) != null) {
            // System.out.println(st); 
            sb.append (st.toLowerCase());
            sb.append (System.getProperty("line.separator"));
        }

        return sb.toString();
    }


    //
    // TODO: Refer to the project document for the exact printout requirements
    //
    public static void main (String args[]) {
        try {
            FosterPorterValdesErickRegEx djre = new FosterPorterValdesErickRegEx ();

            // TODO: put the regular expression for your local part here
            String pattern4_localuser_variant = "([a-z0-9!#$%&*+/=?^_`{|}~-]+(\\.[a-z0-9!#$%&*+/=?^_`{|}~-]+)*|\"[a-z0-9!#$%&*+/=?^_`{|}~.-]+\")";
            String pattern4_domain = "([a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)*|\\[[0-9]{1,3}(\\.[0-9]{1,3}){3}\\])[^a-z0-9-]";
            String pattern5 = pattern4_localuser_variant + "@" + pattern4_domain;

            if (args.length == 0) {
                System.out.println ("Use java FosterPorterValdesErickRegEx FILE");
                return;
            }

            String text2 = djre.loadFile(args[0]);
            //Explaining local part of regex.
            System.out.println ("My regular expression is " + pattern5);
            System.out.println ("My regular expression works as follows: the FIRST part of local, [a-z0-9!#$%&*+/=?^_`{|}~-]+, specifies it must start with one or more lowercase letters a to z, digits 0-9, special characters excluding the single quote");
            System.out.println("the SECOND part of local, (\\.[a-z0-9!#$%&*+/=?^_`{|}~-]+)* , specifies that the first part can be followed by a dot as long as it's followed by any of the allowed letters a-z, digits 0-9" +
                    " or special characters shown above so that a dot cannot be last or be consecutive.");
            System.out.println("the LAST part of local, |\"[a-z0-9!#$%&*+/=?^_`{|}~.-]+\", specifies that the previous two parts of local can be done OR dots can go anywhere and all previous rules about letters, digits, and special characters stay the" +
                    " same if the entire local part is in quotes.");

            System.out.println("The first part of the domain, [a-z0-9]([a-z0-9-]*[a-z0-9])?, is a label. It can start with any letter or digit a-z, 0-9. Hyphens are the only special character allowed but they cannot appear in the beginning or the end.");
            System.out.println("The second part of the domain, (\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)* , is a dot followed by another label zero or more times. ");
            System.out.println("The third part of the domain, |\\[[0-9]{1,3}(\\.[0-9]{1,3}){3}\\], specifies that the domain can be in the format of the two previous lines OR it can be an IP address in brackets starting with 1 to 3 digits followed by a dot" +
                    " followed by another 1 to 3 digits, followed by a dot followed by another 1 to 3 digits, followed by a dot followed by another 1 to 3 digits. The IP address shall be in this format, [123.456.78.90]");
            System.out.println("The last part of the domain, [^a-z0-9-], specifies that the domain must be followed by a character that is not a letter, digit, or hyphen to avoid anything after allowed formatting to match. The last character is removed with" +
                    " str0 = str0.substring (0, str0.length() - 1)");

            int totalCount = djre.search (pattern5, text2); // pattern5
            System.out.println ("The total # of email addresses is " + totalCount);
            System.out.println ("The total # of unique email addresses is " + djre.uniqueEmails.size());

            // Copy the HashMap into a list
            ArrayList<EmailCounter> sorted = new ArrayList<EmailCounter>();
            for (String email : djre.uniqueEmails.keySet()) {
                sorted.add (new EmailCounter (email, djre.uniqueEmails.get (email)));
            }

            // Sort by count, highest first; ties in alphabetical order
            Collections.sort (sorted, (a, b) -> {
                if (a.count != b.count) return b.count - a.count;
                return a.email.compareTo (b.email);
            });

            // Print the top 10
            for (int i = 0; i < 10 && i < sorted.size(); i++) {
                System.out.println ((i + 1) + ") " + sorted.get (i).email + " " + sorted.get (i).count);
            }

        } catch (Exception ex) {
            ex.printStackTrace ();
        }
    }
}

class EmailCounter {
    String email;
    int count;

    EmailCounter (String email, int count) {
        this.email = email;
        this.count = count;

    }
}
