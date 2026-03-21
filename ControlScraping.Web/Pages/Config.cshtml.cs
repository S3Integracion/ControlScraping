using ControlScraping.Web.Services;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;

namespace ControlScraping.Web.Pages;

public class ConfigModel : PageModel
{
    private readonly NodeRegistry _registry;

    public ConfigModel(NodeRegistry registry)
    {
        _registry = registry;
    }

    public IReadOnlyCollection<ControlScraping.Shared.NodeInfo> Nodes { get; private set; } = Array.Empty<ControlScraping.Shared.NodeInfo>();

    [BindProperty]
    public NodeConfig Input { get; set; } = new();

    public void OnGet()
    {
        Nodes = _registry.Nodes;
    }

    public IActionResult OnPostAdd()
    {
        if (string.IsNullOrWhiteSpace(Input.Alias))
        {
            ModelState.AddModelError(string.Empty, "Alias es obligatorio");
            Nodes = _registry.Nodes;
            return Page();
        }
        _registry.AddOrUpdate(Input);
        return RedirectToPage();
    }

    public IActionResult OnPostDelete(string alias)
    {
        if (!string.IsNullOrWhiteSpace(alias))
        {
            _registry.Remove(alias);
        }
        return RedirectToPage();
    }
}
