package service;

import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.vo.PrePersistEntityState;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.jape.wrapper.JapeWrapper;
import br.com.sankhya.mgecomercial.model.facades.helpper.EnvioNotaSefazHelper;
import br.com.sankhya.modelcore.MGEModelException;
import br.com.sankhya.modelcore.auth.AuthenticationInfo;
import br.com.sankhya.modelcore.comercial.*;
import br.com.sankhya.modelcore.comercial.centrais.CACHelper;
import br.com.sankhya.modelcore.comercial.nfe.ServicosNFeHelper2;
import br.com.sankhya.modelcore.util.DynamicEntityNames;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;
import br.com.sankhya.ws.ServiceContext;
import com.sankhya.util.JdbcUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Objects;

import model.ItensNota;
import model.NotaFiscal;
import utils.AutenticacaoSankhya;


public class Servico {
    private static Servico instance;
    private DynamicVO newCabVO = null;
    private static final BigDecimal EXCECAO_TABELA_2001 = BigDecimal.valueOf(41L);
    public static final BigDecimal TOP_ENTRADA = BigDecimal.valueOf(1122);
    public static final BigDecimal TOP_SAIDA = BigDecimal.valueOf(1120);
    public static final BigDecimal TOP_ESPECIAL = BigDecimal.valueOf(1118);
    public static final BigDecimal TOP_ESPECIAL_COMPRA = BigDecimal.valueOf(1123);
    public static final BigDecimal ESCAP_TECH = BigDecimal.valueOf(1319L);
    public static final BigDecimal VE_DIST = BigDecimal.valueOf(1321L);
    AuthenticationInfo authInfo = AuthenticationInfo.getCurrent();


    public static Servico getInstance() {
        if (instance == null) {
            synchronized (Servico.class) {
                if (instance == null) {
                    instance = new Servico();
                }
            }
        }
        return instance;
    }

    public DynamicVO control(NotaFiscal nota) throws Exception {
        BigDecimal nuNota = BigDecimal.ZERO;
        System.out.println("Gerando notas...");
        JdbcWrapper jdbc = null;
        NativeSql sql = null;
        ResultSet rset = null;
        JapeSession.SessionHandle hnd = null;
        String tipMov = getTipMov(nota.getCodTipOperDestin());

        ArrayList<ItensNota> itensNota = new ArrayList<>();
        Double valorTotal = Double.valueOf(0.0D);

        hnd = JapeSession.open();
        hnd.setFindersMaxRows(-1);
        EntityFacade entity = EntityFacadeFactory.getDWFFacade();
        jdbc = entity.getJdbcWrapper();
        jdbc.openSession();

        sql = new NativeSql(jdbc);
        boolean compra = false;
        System.out.println("Tipo per " + nota.getCodTipOperDestin());
        boolean ehVendaEspecial = false;
        if (getTipMov(nota.getCodTipOperDestin()).equals("V") && nota.getSerieNotaDestin().equals("1")) {
            sql.loadSql(getClass(), "/utils/consultaVendas.sql");
        } else if (getTipMov(nota.getCodTipOperDestin()).equals("V") && nota.getSerieNotaDestin().equals("99")) {
            sql.loadSql(getClass(), "/utils/consultaVendasEspecial.sql");
        } else {
            sql.loadSql(getClass(), "/utils/consultaEntradas.sql");
            compra = true;
            if (nota.getCodTipOperDestin().compareTo(new BigDecimal(1123))==0){
                ehVendaEspecial = true;
            }
        }

        System.out.println("Consulta realizada: " + sql.toString());
        rset = sql.executeQuery();
        Collection<BigDecimal> notasVenda = new ArrayList<>();
        DynamicVO notaCriadaVO = null;

        if (!compra) {
            while (rset.next()) {
                LocalDateTime dataFixa = LocalDateTime.of(2025, 2, 28, 0, 0, 0);
                Timestamp timestamp = new Timestamp(System.currentTimeMillis());


                BigDecimal nunota = rset.getBigDecimal("NUNOTA");
                BigDecimal codprod = rset.getBigDecimal("CODPROD");
                //BigDecimal vlrUnit = ComercialUtils.obtemPreco2(EXCECAO_TABELA_2001, codprod, timestamp);

                //Consulta para busca do valor unitário a partir da última nota de compra :)
                String consultaItens = "SELECT VLRUNIT\n" +
                        "FROM (\n" +
                        "    SELECT\n" +
                        "        ITE.VLRUNIT,\n" +
                        "        ITE.CODPROD\n" +
                        "    FROM TGFCAB CAB\n" +
                        "    JOIN TGFITE ITE ON CAB.NUNOTA = ITE.NUNOTA\n" +
                        "    WHERE\n" +
                        "        CAB.CODTIPOPER = 1218\n" +
                        "        AND CAB.DTNEG = (\n" +
                        "            SELECT MAX(C2.DTNEG)\n" +
                        "            FROM TGFCAB C2\n" +
                        "            JOIN TGFITE I2 ON C2.NUNOTA = I2.NUNOTA\n" +
                        "            WHERE C2.CODTIPOPER = CAB.CODTIPOPER\n" +
                        "            AND I2.CODPROD = ITE.CODPROD\n" +
                        "        )\n" +
                        ") T\n" +
                        "WHERE CODPROD = " + codprod;
                ResultSet rsItem = sql.executeQuery(consultaItens);
                BigDecimal vlrUnit = BigDecimal.ZERO;

                if (rsItem.next()) {
                    vlrUnit = rsItem.getBigDecimal("VLRUNIT");
                }

                BigDecimal qtdNeg = rset.getBigDecimal("QTDNEG");
                Double vlrTotalItem = Double.valueOf(vlrUnit.multiply(qtdNeg).doubleValue());

                System.out.println("Preço de tabela:");
                System.out.println("TimeStamp: " + timestamp);
                System.out.println("Preço do produto: " + codprod + " " + vlrUnit);
                System.out.println("Resultados da consulta: " + rset.getBigDecimal("NUNOTA"));

                ItensNota item = new ItensNota();
                item.setCodEmp(BigDecimal.valueOf(1L));
                item.setCodprod(codprod);
                item.setQtdNeg(rset.getBigDecimal("QTDNEG"));
                item.setVlrUnit(Double.valueOf(String.valueOf(vlrUnit)));
                item.setCodVol(rset.getString("CODVOL"));
                item.setControle(rset.getString("CONTROLE"));
                item.setCodLocalOrig(rset.getBigDecimal("CODLOCALORIG"));
                item.setPercDesc(Double.valueOf(rset.getDouble("PERCDESC")));
                item.setVlrDesc(Double.valueOf(rset.getDouble("VLRDESC")));
                item.setVlrST(rset.getBigDecimal("VLRSUBST"));
                item.setBaseST(rset.getBigDecimal("BASESUBSTIT"));
                item.setCodTrib(rset.getBigDecimal("CODTRIB"));
                item.setVlrTot(vlrTotalItem);

                System.out.println("Item Adicionado na nota : " + item.toString());
                itensNota.add(item);
                //sql.executeUpdate("UPDATE TGFITE SET PENDENTE = 'N' WHERE NUNOTA = "+rset.getBigDecimal("NUNOTA")+" AND SEQUENCIA = "+rset.getBigDecimal("SEQUENCIA"));
                sql.executeUpdate("UPDATE TGFCAB SET AD_ENTRADAPENDENTE = 'G' WHERE NUNOTA = " + nunota);
            }


            HashMap<BigDecimal, ItensNota> itensAgrupados = new HashMap<>();
            if (!itensNota.isEmpty()) {

                for (ItensNota item : itensNota) {

                    BigDecimal codprod = item.getCodprod();

                    if (itensAgrupados.containsKey(codprod)) {
                        ItensNota itemExistente = itensAgrupados.get(codprod);
                        itemExistente.setQtdNeg(itemExistente.getQtdNeg().add(item.getQtdNeg()));
                    } else {
                        itensAgrupados.put(codprod, item);
                    }

                    valorTotal += item.getVlrTot().doubleValue();
                }

                System.out.println("Valor da nota: " + valorTotal);
                nota.setVlrNota(valorTotal);

                System.out.println("Vai criar nota fiscal: " + nota);
                notaCriadaVO = criarNota(nota);

                // ENVIA somente os itens agrupados
                inserirItens(new ArrayList<>(itensAgrupados.values()), notaCriadaVO);

                nuNota = notaCriadaVO.asBigDecimal("NUNOTA");

            } else {
                System.out.println("Não há produtos vendidos a partir da empresa ESCAP TECH");
            }
            //confirmarNota(nuNota);
        } else {
            sql = new NativeSql(jdbc);
            if (!ehVendaEspecial) {
                while (rset.next()) {
                    BigDecimal topDestino = new BigDecimal(1122);
                    sql = new NativeSql(jdbc);
                    sql.loadSql(getClass(), "/utils/consultaItensEntradas.sql");
                    sql.setNamedParameter("P_NUNOTA", rset.getBigDecimal("NUNOTA"));

                    ResultSet rsItens = sql.executeQuery();
                    ArrayList<ItensNota> itensEntrada = new ArrayList<>();
                    while (rsItens.next()) {
                        System.out.println("NUNOTA:" + rsItens.getBigDecimal("NUNOTA"));
                        BigDecimal vlrUnit = rsItens.getBigDecimal("VLRUNIT");
                        ItensNota item = new ItensNota();
                        item.setCodEmp(BigDecimal.valueOf(2L));
                        item.setCodprod(rsItens.getBigDecimal("CODPROD"));
                        item.setQtdNeg(rsItens.getBigDecimal("QTDNEG"));
                        item.setVlrUnit(Double.valueOf(String.valueOf(vlrUnit)));
                        item.setCodVol(rsItens.getString("CODVOL"));
                        item.setControle(rsItens.getString("CONTROLE"));
                        item.setCodLocalOrig(rsItens.getBigDecimal("CODLOCALORIG"));
                        item.setPercDesc(Double.valueOf(rsItens.getDouble("PERCDESC")));
                        item.setVlrDesc(Double.valueOf(rsItens.getDouble("VLRDESC")));
                        item.setVlrST(rsItens.getBigDecimal("VLRSUBST"));
                        item.setBaseST(rsItens.getBigDecimal("BASESUBSTIT"));
                        item.setCodTrib(rsItens.getBigDecimal("CODTRIB"));
                        BigDecimal qtdNeg = rsItens.getBigDecimal("QTDNEG");
                        Double vlrTotalItem = Double.valueOf(vlrUnit.multiply(qtdNeg).doubleValue());
                        item.setVlrTot(vlrTotalItem);
                        itensEntrada.add(item);
                    }
                    notasVenda.add(rset.getBigDecimal("NUNOTA"));
                    nota.setVlrNota(rset.getBigDecimal("VLRNOTA").doubleValue());
                    nota.setNumNota(rset.getBigDecimal("NUMNOTA"));
                    nota.setCodTipOperDestin(topDestino);
                    notaCriadaVO = criarNota(nota);
                    inserirItens(itensEntrada, notaCriadaVO);
                    if (notaCriadaVO.asBigDecimal("NUNOTA").compareTo(BigDecimal.ZERO) == 1) {
                        sql.executeUpdate("UPDATE TGFCAB SET AD_ENTRADAPENDENTE = 'G' WHERE NUNOTA = " + rset.getBigDecimal("NUNOTA"));
                    }
                }
            }else{
                //Compra especial
                String queryVlrNota = "SELECT SUM(VLRNOTA) AS VLRNOTATOT FROM TGFCAB CAB WHERE AD_ENTRADAPENDENTE = 'S' AND CAB.NUMNOTA > 0 AND CAB.CODEMP = 1 AND CAB.CODTIPOPER = 1118";
                ResultSet rsVlr = sql.executeQuery(queryVlrNota);
                if (rsVlr.next()) {
                    BigDecimal vlrNota = rsVlr.getBigDecimal("VLRNOTATOT");
                    BigDecimal topDestino = new BigDecimal(1123);
                    sql = new NativeSql(jdbc);
                    sql.loadSql(getClass(), "/utils/consultaItensEntradasEspeciais.sql");
                    ResultSet rsItens = sql.executeQuery();
                    ArrayList<ItensNota> itensEntrada = new ArrayList<>();
                    while (rsItens.next()){
                        BigDecimal vlrUnit = rsItens.getBigDecimal("VLRUNIT");
                        ItensNota item = new ItensNota();
                        item.setCodEmp(BigDecimal.valueOf(2L));
                        item.setCodprod(rsItens.getBigDecimal("CODPROD"));
                        item.setQtdNeg(rsItens.getBigDecimal("QTDNEG"));
                        item.setVlrUnit(Double.valueOf(String.valueOf(vlrUnit)));
                        item.setCodVol(rsItens.getString("CODVOL"));
                        item.setControle(rsItens.getString("CONTROLE"));
                        item.setCodLocalOrig(rsItens.getBigDecimal("CODLOCALORIG"));
                        item.setPercDesc(Double.valueOf(rsItens.getDouble("PERCDESC")));
                        item.setVlrDesc(Double.valueOf(rsItens.getDouble("VLRDESC")));
                        item.setVlrST(rsItens.getBigDecimal("VLRSUBST"));
                        item.setBaseST(rsItens.getBigDecimal("BASESUBSTIT"));
                        item.setCodTrib(rsItens.getBigDecimal("CODTRIB"));
                        BigDecimal qtdNeg = rsItens.getBigDecimal("QTDNEG");
                        Double vlrTotalItem = Double.valueOf(vlrUnit.multiply(qtdNeg).doubleValue());
                        item.setVlrTot(vlrTotalItem);
                        itensEntrada.add(item);
                    }
                    nota.setVlrNota(vlrNota.doubleValue());
                    nota.setNumNota(BigDecimal.ZERO);
                    nota.setCodTipOperDestin(topDestino);
                    notaCriadaVO = criarNota(nota);
                    inserirItens(itensEntrada, notaCriadaVO);
                    if (notaCriadaVO.asBigDecimal("NUNOTA").compareTo(BigDecimal.ZERO) == 1) {
                        String queryVendasEspeciais = "SELECT NUNOTA FROM TGFCAB CAB WHERE  AD_ENTRADAPENDENTE = 'S' AND CAB.NUMNOTA > 0 AND CAB.CODEMP = 1 AND CAB.CODTIPOPER = 1118";
                        ResultSet rsVendas = sql.executeQuery(queryVendasEspeciais);
                        while (rsVendas.next()) {
                            sql.executeUpdate("UPDATE TGFCAB SET AD_ENTRADAPENDENTE = 'G' WHERE NUNOTA = "+rsVendas.getBigDecimal("NUNOTA"));
                        }
                    }
                }
            }
        }

        JdbcUtils.closeResultSet(rset);
        NativeSql.releaseResources(sql);
        JdbcWrapper.closeSession(jdbc);
        JapeSession.close(hnd);

        return notaCriadaVO;
    }


    public void confirmarNota(BigDecimal nuNota) throws Exception {
        //BarramentoRegra barramento = BarramentoRegra.build((Class) CentralFaturamento.class, "regrasConfirmacaoSilenciosa.xml", authInfo);
//        JapeSession.SessionHandle hnd = null;
//        hnd = JapeSession.open();
//        try {
//            hnd.execWithTX(new JapeSession.TXBlock() {
//                public void doWithTx() throws Exception {
//                    CACHelper cacHelper = new CACHelper();
//                    cacHelper.processarConfirmacao(nuNota);
//                }
//            });
//            JapeSession.close(hnd);
//        } catch (Exception e) {
//            throw new Exception("Falha na confirmação: " + e.getMessage());
//        }
        CACHelper cacHelper = new CACHelper();
        cacHelper.processarConfirmacao(nuNota, false);
        System.out.println("Finalizou confirmação de nota: " + nuNota);
    }


    public void geraLoteDeProduto() throws Exception {
        JdbcWrapper jdbc = null;
        NativeSql sql = null;
        ResultSet rset = null;
        JapeSession.SessionHandle hnd = null;
        System.out.println("Iniciou geração de lote de Produtos");


        ServicosNFeHelper2 nfeHelper = ServicosNFeHelper2.build();
        Collection<BigDecimal> nuNotas = new ArrayList<>();

        hnd = JapeSession.open();
        hnd.setFindersMaxRows(-1);
        EntityFacade entity = EntityFacadeFactory.getDWFFacade();
        jdbc = entity.getJdbcWrapper();
        jdbc.openSession();

        sql = new NativeSql(jdbc);
        sql.appendSql("SELECT\n    NUNOTA\n FROM\n    TGFCAB\n WHERE\n    ISNULL(STATUSNFE,'N') <> 'A'\n AND\n    STATUSNOTA = 'L'\n AND NUMNOTA = 0");


        ResultSet rs = sql.executeQuery();

        while (rs.next()) {
            System.out.println("Vai gerar lote de produto para " + rs.getBigDecimal("NUNOTA"));
            nuNotas.add(rs.getBigDecimal("NUNOTA"));
        }

        nfeHelper.gerarLotes(nuNotas);

        EnvioNotaSefazHelper nf = new EnvioNotaSefazHelper();
        nf.gerarLoteNotas(nuNotas);

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        System.out.println(sw.toString());
        System.out.println("Erro durante a geração do lote de Produtos:");
    }


    public String getTipMov(BigDecimal top) throws Exception {
        String tip = "";

        DynamicVO topVO = ComercialUtils.getTipoOperacao(top);
        tip = topVO.asString("TIPMOV");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        System.out.println(sw.toString());

        return tip;
    }

    public BigDecimal proximaNunota() throws Exception {
        JapeSession.SessionHandle hnd = null;
        JdbcWrapper jdbc = null;
        BigDecimal nunota = BigDecimal.ZERO;


        hnd = JapeSession.open();
        EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();

        jdbc = dwfFacade.getJdbcWrapper();
        jdbc.openSession();

        CallableStatement cstmt = jdbc.getConnection().prepareCall("{call STP_KEYGEN_TGFNUM(?,?,?,?,?,?)}");
        cstmt.setQueryTimeout(60);

        cstmt.setString(1, "TGFCAB");
        cstmt.setBigDecimal(2, BigDecimal.ONE);
        cstmt.setString(3, "TGFCAB");
        cstmt.setString(4, "NUNOTA");
        cstmt.setBigDecimal(5, BigDecimal.ZERO);

        cstmt.registerOutParameter(6, 2);

        cstmt.execute();

        nunota = (BigDecimal) cstmt.getObject(6);
        System.out.println("Saida: " + nunota);
        System.out.println("Proxima NUNOTA: " + nunota);

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        System.out.println("Erro ao resgatar PK da nunota:");

        JdbcWrapper.closeSession(jdbc);
        JapeSession.close(hnd);


        return nunota;
    }

    public DynamicVO criarNota(NotaFiscal modeloCab) throws Exception {
        System.out.println("============ ENTROU NO MONTAR NOTA ===========");
        AutenticacaoSankhya autenticacaoSankhya = new AutenticacaoSankhya();
        ServiceContext serviceContext = autenticacaoSankhya.authentication();


        EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();

        DynamicVO cabVO = (DynamicVO) dwfFacade.getDefaultValueObjectInstance("CabecalhoNota");
        DynamicVO topVO = ComercialUtils.getTipoOperacao(modeloCab.getCodTipOperDestin());
        cabVO.setProperty("CODEMP", modeloCab.getCodEmp());
        cabVO.setProperty("CODFUNC", modeloCab.getCodFunc());
        cabVO.setProperty("CODPARC", modeloCab.getCodParc());
        cabVO.setProperty("VLRNOTA", BigDecimal.valueOf(modeloCab.getVlrNota().doubleValue()));
        cabVO.setProperty("DTNEG", new Timestamp(System.currentTimeMillis()));
        cabVO.setProperty("DTFATUR", new Timestamp(System.currentTimeMillis()));
        cabVO.setProperty("CODCENCUS", modeloCab.getCodCencus());
        cabVO.setProperty("CODNAT", modeloCab.getCodNat());
        cabVO.setProperty("TIPMOV", topVO.asString("TIPMOV"));
        System.out.println("NUMNOTA no cabeçalho " + modeloCab.getNumNota());
        //cabVO.setProperty("NUMNOTA", modeloCab.getNumNota());
        cabVO.setProperty("CHAVENFE", modeloCab.getChaveNfe());
        cabVO.setProperty("CODTIPVENDA", modeloCab.getCodTipVenda());
        cabVO.setProperty("SERIENOTA", modeloCab.getSerieNotaDestin());
        cabVO.setProperty("CODTIPOPER", modeloCab.getCodTipOperDestin());
        cabVO.setProperty("DHTIPOPER", topVO.asTimestamp("DHALTER"));
        cabVO.setProperty("CODMODDOCNOTA", new BigDecimal(55));
        if (topVO.asString("TIPMOV").equals("V")) {
            cabVO.setProperty("AD_ENTRADAPENDENTE", "S");
        } else {
            cabVO.setProperty("NUMNOTA", modeloCab.getNumNota());
        }
        CACHelper cacHelper = new CACHelper();
        PrePersistEntityState cabPreState = PrePersistEntityState.build(dwfFacade, "CabecalhoNota", cabVO);

        BarramentoRegra barramentoRegra = cacHelper.incluirAlterarCabecalho(serviceContext, cabPreState);
        this.newCabVO = barramentoRegra.getState().getNewVO();
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        System.out.println("Erro ao salvar nota de venda criada ...");

        if (this.newCabVO != null) {
            System.out.println("+++VALIDAÇÃO POSITIVA+++\nCabVO: " + this.newCabVO.asBigDecimal("NUNOTA"));
            return this.newCabVO;
        }
        System.out.println("+++VALIDAÇÃO NEGATIVA+++\nCabVO: ");


        System.out.println("================= SAIU NO MONTAR NOTA ===========");
        return null;
    }


    public void inserirItens(ArrayList<ItensNota> listaItens, DynamicVO dadosVO) throws Exception {
        System.out.println("InserirItens().");
        BigDecimal nunota = dadosVO.asBigDecimal("NUNOTA");

        System.out.println("Lista de itens no Inserir Itens: " + listaItens);
        AutenticacaoSankhya autenticacaoSankhya = new AutenticacaoSankhya();
        ServiceContext serviceContext = autenticacaoSankhya.authentication();
        EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();
        CACHelper cacHelper = new CACHelper();
        Collection<PrePersistEntityState> itensNota = new ArrayList<>();

        for (ItensNota item : listaItens) {

            DynamicVO itemVO = (DynamicVO) dwfFacade.getDefaultValueObjectInstance("ItemNota");
            itemVO.setProperty("NUNOTA", nunota);
            itemVO.setProperty("CODPROD", item.getCodprod());
            itemVO.setProperty("QTDNEG", item.getQtdNeg());
            itemVO.setProperty("VLRUNIT", BigDecimal.valueOf(item.getVlrUnit().doubleValue()));
            itemVO.setProperty("CODVOL", item.getCodVol());
            itemVO.setProperty("CONTROLE", item.getControle());
            itemVO.setProperty("CODLOCALORIG", item.getCodLocalOrig());
            itemVO.setProperty("PERCDESC", BigDecimal.ZERO);
            itemVO.setProperty("VLRDESC", BigDecimal.ZERO);
            itemVO.setProperty("BASESUBSTIT", item.getBaseST());
            itemVO.setProperty("VLRSUBST", item.getVlrST());
            itemVO.setProperty("VLRTOT", BigDecimal.valueOf(item.getVlrTot().doubleValue()));
            itemVO.setProperty("CODTRIB", item.getCodTrib());

            PrePersistEntityState itePreState = PrePersistEntityState.build(dwfFacade, "ItemNota", itemVO);
            itensNota.add(itePreState);
        }

        cacHelper.incluirAlterarItem(nunota, serviceContext, itensNota, true);

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        System.out.println("Erro no Inserir Itens:");
    }

    public String encontrarChaveNfe(BigDecimal nunota) throws Exception {
        JdbcWrapper jdbc = null;
        NativeSql sql = null;
        ResultSet rset = null;
        JapeSession.SessionHandle hnd = null;
        String chaveNfe = "";

        hnd = JapeSession.open();
        hnd.setFindersMaxRows(-1);
        EntityFacade entity = EntityFacadeFactory.getDWFFacade();
        jdbc = entity.getJdbcWrapper();
        jdbc.openSession();

        sql = new NativeSql(jdbc);

        sql.appendSql("SELECT CHAVENFE FROM TGFNFE WHERE NUNOTA = :NUNOTA");

        sql.setNamedParameter("NUNOTA", nunota);

        rset = sql.executeQuery();

        if (rset.next()) {
            chaveNfe = rset.getString("CHAVENFE");
        }
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        System.out.println("Erro ao consulta CHAVENFE da origem");
        JdbcUtils.closeResultSet(rset);
        NativeSql.releaseResources(sql);
        JdbcWrapper.closeSession(jdbc);
        JapeSession.close(hnd);


        return chaveNfe;
    }

    public BigDecimal geraCompra(DynamicVO cabVendaVO) throws Exception {
        System.out.println("============ ENTROU NO MONTAR NOTA ===========");
        AutenticacaoSankhya autenticacaoSankhya = new AutenticacaoSankhya();
        ServiceContext serviceContext = autenticacaoSankhya.authentication();


        EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();
        JapeWrapper cadDao = JapeFactory.dao(DynamicEntityNames.CABECALHO_NOTA);
        DynamicVO cabVO = cadDao.findByPK(cabVendaVO.asBigDecimal("NUNOTA"));
        DynamicVO topVO = ComercialUtils.getTipoOperacao(TOP_ENTRADA);
        //Criar top de compra
        cabVO.setProperty("CODTIPOPER", TOP_ENTRADA);
        //Criar top de compra
        cabVO.setProperty("TIPMOV", topVO.asString("TIPMOV"));
        cabVO.setProperty("DHTIPOPER", topVO.asTimestamp("DHALTER"));
        cabVO.setProperty("CODEMP", new BigDecimal(2));
        cabVO.setProperty("CODPARC", VE_DIST);
        CACHelper cacHelper = new CACHelper();
        PrePersistEntityState cabPreState = PrePersistEntityState.build(dwfFacade, "CabecalhoNota", cabVO);

        BarramentoRegra barramentoRegra = cacHelper.incluirAlterarCabecalho(serviceContext, cabPreState);
        DynamicVO VOCompra = barramentoRegra.getState().getNewVO();

        JapeWrapper itemDao = JapeFactory.dao(DynamicEntityNames.ITEM_NOTA);
        Collection<DynamicVO> itensVO = itemDao.find("NUNOTA = ?", cabVendaVO.asBigDecimal("NUNOTA"));
        Collection<PrePersistEntityState> itensNota = new ArrayList<>();
        for (DynamicVO itemVO : itensVO) {
            PrePersistEntityState itePreState = PrePersistEntityState.build(dwfFacade, "ItemNota", itemVO);
            itensNota.add(itePreState);
        }
        cacHelper.incluirAlterarItem(VOCompra.asBigDecimal("NUNOTA"), serviceContext, itensNota, false);
        return VOCompra.asBigDecimal("NUNOTA");
    }

}
