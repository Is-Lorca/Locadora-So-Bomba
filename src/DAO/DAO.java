package DAO;

import clientes.Cliente;

public abstract class DAO<E> {
    public abstract boolean salvar(E obj);
    public abstract boolean excluir(int obj);
    public abstract int buscarId(E obj);
}
