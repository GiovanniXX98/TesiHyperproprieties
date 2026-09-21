package it.univr.tesi.domain3.transitivita;
public class DefaultCookie {
    public int name;
    public int path;
    public int domain;
    public int compare(DefaultCookie o1, DefaultCookie o2) {
        if (o1.name > o2.name) return 1;
        else {
            if (o1.name < o2.name) return -1;
            else {
                if (o1.path > o2.path) return 1;
                else {
                    if (o1.path < o2.path) return -1;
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
