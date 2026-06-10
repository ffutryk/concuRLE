package ar.edu.unq.concurle.concurrency;

import java.util.List;

import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;

public class PromiseTokens extends Promise<List<RleToken>> implements FutureTokens {}
