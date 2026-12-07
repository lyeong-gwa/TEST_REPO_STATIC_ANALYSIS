namespace Board.Api.Support;

/// <summary>부모를 따라 올라가는 트리 노드의 공통 동작(카테고리 트리, 댓글 트리, 메뉴 트리).</summary>
public abstract class TreeNode<T> where T : TreeNode<T>
{
    public abstract T? Parent { get; }

    public T Root
    {
        get
        {
            // [BadCode][TYP-20] this 를 타입 매개변수 T 로 캐스팅
            T current = (T)this;
            while (current.Parent != null)
            {
                current = current.Parent;
            }
            return current;
        }
    }

    public int Depth
    {
        get
        {
            int depth = 0;
            // [BadCode][TYP-20] this 를 타입 매개변수 T 로 캐스팅
            T current = (T)this;
            while (current.Parent != null)
            {
                current = current.Parent;
                depth++;
            }
            return depth;
        }
    }

    public List<T> Ancestors()
    {
        var result = new List<T>();
        // [BadCode][TYP-20] this 를 타입 매개변수 T 로 캐스팅
        T current = (T)this;
        while (current.Parent != null)
        {
            current = current.Parent;
            result.Add(current);
        }
        return result;
    }
}

/// <summary>카테고리 트리의 노드.</summary>
public sealed class CategoryNode : TreeNode<CategoryNode>
{
    private readonly CategoryNode? _parent;

    public CategoryNode(CategoryNode? parent)
    {
        _parent = parent;
    }

    public override CategoryNode? Parent => _parent;
}
