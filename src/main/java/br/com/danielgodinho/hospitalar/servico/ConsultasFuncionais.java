package br.com.danielgodinho.hospitalar.servico;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

public final class ConsultasFuncionais {
    private ConsultasFuncionais() { }

    public static <T> List<T> filtrar(List<T> dados, Predicate<T> criterio, Comparator<T> ordem) {
        return dados.stream().filter(criterio).sorted(ordem).toList();
    }

    public static <T> long contar(List<T> dados, Predicate<T> criterio) {
        return dados.stream().filter(criterio).count();
    }

    public static <T,K> Map<K,Long> agrupar(List<T> dados, Function<T,K> chave) {
        return dados.stream().collect(Collectors.groupingBy(chave, Collectors.counting()));
    }
}
