from xml.etree import ElementTree as ET

resources_ele = ET.Element('resources')


def generate_dp_xml(px_2_sp_f):
    for i in range(0, 1921):
        dimen_ele = ET.SubElement(resources_ele, 'dimen', {'name': 'dimen_for_sp_%d_px' % i})
        dimen_ele.text = '%fsp' % px_2_sp_f(i)

    tree = ET.ElementTree(resources_ele)
    tree.write('sp_dimens.xml')


def px_2_sp(px):
    return px * (160/180)*0.8

generate_dp_xml(px_2_sp)
