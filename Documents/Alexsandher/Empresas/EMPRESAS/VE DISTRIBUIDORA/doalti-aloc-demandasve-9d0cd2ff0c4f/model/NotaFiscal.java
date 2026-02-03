/*     */ package model;
/*     */ 
/*     */ import java.math.BigDecimal;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class NotaFiscal
/*     */ {
/*     */   private BigDecimal codEmp;
/*     */   private BigDecimal codFunc;
/*     */   private BigDecimal codParc;
/*     */   private Double VlrNota;
/*     */   private BigDecimal CodCencus;
/*     */   
/*     */   public String toString() {
/*  18 */     return "NotaFiscal{numNota=" + this.numNota + ", codEmp=" + this.codEmp + ", codFunc=" + this.codFunc + ", codParc=" + this.codParc + ", VlrNota=" + this.VlrNota + ", CodCencus=" + this.CodCencus + ", CodNat=" + this.CodNat + ", CodTipVenda=" + this.CodTipVenda + ", chaveNfe=" + this.chaveNfe + '}';
/*     */   }
/*     */ 
/*     */   
/*     */   private BigDecimal CodNat;
/*     */   
/*     */   private BigDecimal CodTipVenda;
/*     */   
/*     */   private BigDecimal numNota;
/*     */   private String chaveNfe;
/*     */   private String SerieNotaDestin;
/*     */   private BigDecimal CodTipOperDestin;
/*     */   
/*     */   public String getChaveNfe() {
/*  32 */     return this.chaveNfe;
/*     */   }
/*     */   
/*     */   public void setChaveNfe(String chaveNfe) {
/*  36 */     this.chaveNfe = chaveNfe;
/*     */   }
/*     */   
/*     */   public BigDecimal getNumNota() {
/*  40 */     return this.numNota;
/*     */   }
/*     */   
/*     */   public void setNumNota(BigDecimal numNota) {
/*  44 */     this.numNota = numNota;
/*     */   }
/*     */   
/*     */   public String getSerieNotaDestin() {
/*  48 */     return this.SerieNotaDestin;
/*     */   }
/*     */   
/*     */   public void setSerieNotaDestin(String serieNotaDestin) {
/*  52 */     this.SerieNotaDestin = serieNotaDestin;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public BigDecimal getCodEmp() {
/*  59 */     return this.codEmp;
/*     */   }
/*     */   
/*     */   public void setCodEmp(BigDecimal codEmp) {
/*  63 */     this.codEmp = codEmp;
/*     */   }
/*     */   
/*     */   public BigDecimal getCodFunc() {
/*  67 */     return this.codFunc;
/*     */   }
/*     */   
/*     */   public void setCodFunc(BigDecimal codFun) {
/*  71 */     this.codFunc = codFun;
/*     */   }
/*     */   
/*     */   public BigDecimal getCodParc() {
/*  75 */     return this.codParc;
/*     */   }
/*     */   
/*     */   public void setCodParc(BigDecimal codParc) {
/*  79 */     this.codParc = codParc;
/*     */   }
/*     */   
/*     */   public Double getVlrNota() {
/*  83 */     return this.VlrNota;
/*     */   }
/*     */   
/*     */   public void setVlrNota(Double vlrNota) {
/*  87 */     this.VlrNota = vlrNota;
/*     */   }
/*     */   
/*     */   public BigDecimal getCodCencus() {
/*  91 */     return this.CodCencus;
/*     */   }
/*     */   
/*     */   public void setCodCencus(BigDecimal codCencus) {
/*  95 */     this.CodCencus = codCencus;
/*     */   }
/*     */   
/*     */   public BigDecimal getCodNat() {
/*  99 */     return this.CodNat;
/*     */   }
/*     */   
/*     */   public void setCodNat(BigDecimal codNat) {
/* 103 */     this.CodNat = codNat;
/*     */   }
/*     */   
/*     */   public BigDecimal getCodTipVenda() {
/* 107 */     return this.CodTipVenda;
/*     */   }
/*     */   
/*     */   public void setCodTipVenda(BigDecimal codTipVenda) {
/* 111 */     this.CodTipVenda = codTipVenda;
/*     */   }
/*     */   
/*     */   public BigDecimal getCodTipOperDestin() {
/* 115 */     return this.CodTipOperDestin;
/*     */   }
/*     */   
/*     */   public void setCodTipOperDestin(BigDecimal codTipOperDestin) {
/* 119 */     this.CodTipOperDestin = codTipOperDestin;
/*     */   }
/*     */ }


/* Location:              C:\Users\vinicius.trindade\Downloads\faturar.jar!\model\NotaFiscal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */