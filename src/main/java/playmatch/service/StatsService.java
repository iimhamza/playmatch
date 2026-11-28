package playmatch.service;

import playmatch.dao.ConsultationDAO;

import java.sql.SQLException;
import java.util.Map;

/** Statistiques affichées à l'administrateur. */
public class StatsService {
    public Map<String, String> statistiques() throws SQLException { return new ConsultationDAO().statistiques(); }
}
