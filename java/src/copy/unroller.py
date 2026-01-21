import os
from jinja2 import Environment, FileSystemLoader

# Configuration
TEMPLATE_DIR = '.'  # Look in the current directory
OUTPUT_DIR = '.' # Adjust this to your actual package path

def render_templates():
    # Setup Jinja environment
    env = Environment(loader=FileSystemLoader(TEMPLATE_DIR))

    # Example data you might want to use in your templates
    context = {}

    # Find all .j2 files
    for file in os.listdir(TEMPLATE_DIR):
        if file.endswith(".j2"):
            print(f"Unrolling: {file}...")
            template = env.get_template(file)
            rendered_code = template.render(context)

            # Remove .j2 extension for the output filename
            output_file = os.path.join(OUTPUT_DIR, file.replace('.j2', ''))

            with open(output_file, 'w') as f:
                f.write(rendered_code)
            print(f"Generated: {output_file}")

if __name__ == "__main__":
    # Create output dir if it doesn't exist
    if not os.path.exists(OUTPUT_DIR):
        os.makedirs(OUTPUT_DIR)
    render_templates()