package dao;

import java.util.List;

public interface GenericDAO<T> {
    void inserir(T entidade);
    void atualizar(T entidade);
    void excluir(int id);
    List<T> listarTodos();
}
