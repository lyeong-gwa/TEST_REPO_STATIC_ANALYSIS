namespace Board.Api.Support;

/// <summary>부모를 따라 올라가는 트리 노드의 공통 동작(카테고리 트리, 댓글 트리, 메뉴 트리).</summary>
public abstract class TreeNode<T> where T : TreeNode<T>
{
    public abstract T? Parent { get; }

    public abstract T Self { get; }

    public T Root
    {
        get
        {
            // [GoodCode][TYP-20] 추상 속성 Self 로 자기 자신을 얻음
            T current = Self;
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
            // [GoodCode][TYP-20] 추상 속성 Self 로 자기 자신을 얻음
            T current = Self;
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
        // [GoodCode][TYP-20] 추상 속성 Self 로 자기 자신을 얻음
        T current = Self;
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

    public override CategoryNode Self => this;
}
