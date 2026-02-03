package view;

import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.jape.wrapper.JapeWrapper;
import org.cuckoo.core.ScheduledAction;
import org.cuckoo.core.ScheduledActionContext;
import service.Servico;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collection;

public class ConfirmaNotas implements AcaoRotinaJava, ScheduledAction {
    @Override
    public void doAction(ContextoAcao contexto) throws Exception {
        try {
            JdbcWrapper jdbc = JapeFactory.getEntityFacade().getJdbcWrapper();
            NativeSql sql = new NativeSql(jdbc);
            Servico servico = new Servico();
            String consulta = "SELECT NUNOTA,TIPMOV,AD_ENTRADAPENDENTE,NUMNOTA FROM TGFCAB CAB --WHERE NUNOTA IN (237988,237987)\n" +
                    "WHERE\n" +
                    "    (CAB.STATUSNOTA <> 'L'\n" +
                    "AND\n" +
                    "    CAB.AD_ENTRADAPENDENTE = 'S'\n" +
                    "AND\n" +
                    "    CAB.TIPMOV = 'V')\n" +
                    "OR\n" +
                    "    (CAB.NUNOTA IN (SELECT NUNOTA FROM TGFCAB C WHERE C.NUMNOTA = CAB.NUMNOTA AND C.TIPMOV = 'C' AND C.NUMNOTA > 0 AND CAST(C.DTNEG AS DATE) = CONVERT(DATE, GETDATE()))) \n";
            ResultSet rs = sql.executeQuery(consulta);
            Collection<BigDecimal> nuNotas = new ArrayList<>();
            while (rs.next()) {
                nuNotas.add(rs.getBigDecimal("NUNOTA"));
            }
            jdbc.closeSession();
            rs.close();
            for (BigDecimal nuNota : nuNotas){
                try {
                    servico.confirmarNota(nuNota);
                }catch (Exception e2){
                    System.out.println();
                }
            }
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void onTime(ScheduledActionContext scheduledActionContext) {

    }
}
