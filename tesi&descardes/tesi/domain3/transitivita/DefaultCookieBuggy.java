package it.univr.tesi.domain3.transitivita;
public class DefaultCookieBuggy {
    public int name;
    public int path;
    public int domain;
    public int compare(DefaultCookieBuggy o1, DefaultCookieBuggy o2) {
        if (o1.name > o2.name) return 1;
        else {
            if (o1.name < o2.name) return -1;
            else {
                if (o1.path == 0) return 0;
                else {
                    if (o2.path == 0) return 0;
                    else {
                        if (o1.path > o2.path) return 1;
                        else {
                            if (o1.path < o2.path) return -1;
                            else {
                                if (o1.domain == 0) return 0;
                                else {
                                    if (o2.domain == 0) return 0;
                                    else {
                                        if (o1.domain > o2.domain) return 1;
                                        else {
                                            if (o1.domain < o2.domain) return -1;
                                            else return 0;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
